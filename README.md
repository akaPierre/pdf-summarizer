# 📄 PDF Summarizer

Web App to summarize PDF files and texts using AI (OpenAI GPT).

## ✨ Functionalities

- Upload PDF files with automatic text extraction
- Manually paste text to create a summary
- Summary generation via OpenAI GPT
- History of generated summaries
- View original text vs. summarized text
- Delete summaries

## 🛠️ Technologies

| Layer | Technology |
|---|---|
| Backend | Java 21 + Spring Boot 3.5.13 |
| Frontend | Thymeleaf + HTML/CSS/JS |
| Database | H2 (local file) |
| AI | OpenAI GPT-4.o-mini |
| PDF | Apache PDFBox 3 |

## ⚙️ How to run locally

### Prerequisites
- Java 21+
- Maven 3.6.3+
- OpenAI API Key ([get it here](https://platform.openai.com/api-keys))

### Step by step

**1. Clone the repository**
```bash
git clone https://github.com/akaPierre/pdf-summarizer.git
cd pdf-summarizer
```

**2. Setup the credentials**
```bash
cp application.properties.template src/main/resources/application.properties
```
Open `src/main/resources/application.properties` and replace `sk-YOUR_KEY_HERE` with your own OpenAI key.

**3. Run**
```bash
mvn spring-boot:run
```

**4. Access**
- Application: http://localhost:8080
- H2 Console: http://localhost:8080/h2-console

## 📁 Project Structure
```bash
src/main/java/com/summaryai/pdfsummarizer/
├── controller/ # HTTP Routes
├── service/ # Business logic, PDF, OpenAI
├── model/ # JPA Entity
├── repository/ # Database Access
└── dto/ # Transfer Objects
```

## 🔒 Security

The file `application.properties` is inside `.gitignore` and **never versioned**.
Always use `application.properties.template` as reference.