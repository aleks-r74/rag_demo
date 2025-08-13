<h1>📄 Retrieval-Augmented Generation (RAG) with Spring AI and PostgreSQL + pgVector</h1>

<h2>📌 Overview</h2>
<p><strong>Retrieval-Augmented Generation (RAG)</strong> improves LLM responses by providing relevant external context during generation.</p>
<p>Check <strong>Presentation (Readme).pdf</strong> for demo.</p>
<p>This example demonstrates:</p>
<ul>
<li>Using vector database for storing documents.</li>
<li>Using <strong>Spring AI tools</strong> so the LLM can fetch context dynamically.</li>
<li>Using semantic search in the database</li>
</ul>

<h2>🛠 Tech Stack</h2>
<ul>
<li><strong>Spring AI</strong> – unified interface for interacting with multiple LLMs.</li>
<li><strong>PostgreSQL + pgVector</strong> – stores embeddings and enables semantic search.</li>
<li><strong>Java 17+</strong></li>
</ul>

<h2>✨ Features</h2>
<ol>
<li>Endpoint http://localhost/context?q='input from user'​ Uses simple similarity search in the DB and returns found Documents​</li>
<li>Endpoint http://localhost/answers?q='input from user'​ Calls LLM with instructions regarding the tool and user prompt​</li>
</ol>

<h2>🔄 How It Works</h2>
<ol>
<li><strong>DocumentService</strong> – Save text and metadata as <code>Document</code> objects in the vector store.</li>
<li><strong>ContextRetriever</strong> – Perform similarity search, let the LLM call the retrieval tool.</li>
<li><strong>Web</strong> – simple RestController defining endpoints</li>
</ol>

<h2>🚀 Running the Project</h2>
<ol>
<li>Install <strong>PostgreSQL</strong> with pg-vector</li>
<li>create db "mydb" with table in the public schema using script from the "resources" folder.</li>
<li>Configure your database connection and LLM API key in <code>application.properties</code>.</li>
<li>Adjust system prompt in the Web class and tool description in the ContextRetriever class</code>.</li>
<li>Put files you want to use as context into the "docs" folder and run the project</code>.</li>
<li>Test queries via REST endpoint or integrated client.</li>
</ol>


