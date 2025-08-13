package com.alexportfolio.service;

import lombok.extern.log4j.Log4j2;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Log4j2
public class DocumentService {

    @Value("${documentDirectory}")
    private String documentDirectory;

    @Autowired
    VectorStore vectorStore;

    public void updateStore(){
        try{
            var files = Files.list(Path.of(documentDirectory))
                    .filter(Files::isRegularFile)
                    .toList();
            var fullLengthDocs = readFilesToDocs(files);
            var chunkedDocs = docsToNumberedChunks(fullLengthDocs);

            vectorStore.add(chunkedDocs);

            Path processedDir = Path.of(documentDirectory, "processed");
            Files.createDirectories(processedDir);
            for (var file : files) {
                Path target = processedDir.resolve(file.getFileName());
                Files.move(file, target);
            }
        }
        catch (Exception e){
            log.info("Error while updating vector Store");
            log.error(e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private List<Document> readFilesToDocs(List<Path> files)  {
        List<Document> documentList = new ArrayList<>();
        for(var path: files)
            try {
                Resource resource = new ByteArrayResource(Files.readAllBytes(path));
                TikaDocumentReader reader = new TikaDocumentReader(resource);
                reader.get().forEach(document -> {
                    document.getMetadata().put("source", path.getFileName().toString());
                    documentList.add(document);
                });
            } catch (IOException e) {
                    throw new RuntimeException(e);
            }
        return documentList;
    }

    private List<Document> docsToNumberedChunks(List<Document> docs){
        TextSplitter splitter = TokenTextSplitter.builder()
                .withChunkSize(500)
                .withMinChunkLengthToEmbed(0)
                .withKeepSeparator(true)
                .build();
        List<Document> chunks = splitter.split(docs);
        Map<String, List<Document>> groupedByDoc = chunks.stream()
                .collect(Collectors.groupingBy(ch->(String)ch.getMetadata().get("source")));

        List<Document> outputList = new ArrayList<>();
        for(String docName: groupedByDoc.keySet()){
            List<Document> docChunks = groupedByDoc.get(docName);
            for(int i=0; i < docChunks.size(); i++) {
                var metaData = new HashMap<>(docChunks.get(i).getMetadata());
                metaData.put("chunk", String.valueOf(i));
                var upd = docChunks.get(i).mutate().metadata(metaData).build();
                outputList.add(upd);
            }
        }
        return outputList;
    }
}
