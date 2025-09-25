# Spring AI RAG Template

## 📌 Overview
This project is a **Spring Boot + Spring AI template** for building advanced **Retrieval-Augmented Generation (RAG)** applications.  

Unlike a simple RAG pipeline, this template is configured with an **agentic process** that allows the system to decide when to use 
the **vector database** and when to rely directly on the model.  

The default datasource is the **LatentGOLD documentation**, but the setup is fully adaptable to **PDF documents** and **web pages**.  

The model integration is based on **OpenAI models** (GPT 5).

---

## ✨ Key Features
- ✅ **Spring Boot + Spring AI** integration out of the box  
- ✅ **Agentic RAG workflow** (smart retrieval, not always vector-based)  
- ✅ **PostgreSQL 18** configuration (using its latest features)  
- ✅ **Java 24 Virtual Threads** for high concurrency and efficient scaling  
- ✅ **Chat memory + advisors** for conversational consistency  
- ✅ **Custom tools** (`RagTools`) to extend RAG with specialized behaviors  
- ✅ **Adaptable datasources** (LatentGOLD docs → PDFs, websites, etc.)  
- ✅ **OpenAI model integration**  

---

## 🚀 Getting Started

### Prerequisites
- **Java 24** (virtual thread support)  
- **Gradle** (wrapper included)  
- **Node.js + npm** (for optional frontend with Vaadin/Hilla)  
- **Docker** (for PostgreSQL and vector store)  

### Installation
```bash
git clone https://github.com/your-username/spring-ai-rag-template.git
cd spring-ai-rag-template
./gradlew bootRun
```
