# Flipbook Maker

A complete full-stack web application that transforms videos into print-ready flipbook PDFs with an interactive preview.

## 🎬 Features

- **Video Upload**: Drag-and-drop interface supporting mp4, mov, and avi formats (up to 100MB)
- **Smart Frame Extraction**: Evenly-spaced frame extraction using FFmpeg at 300 DPI for print quality
- **Customizable Settings**:
  - Frame count (10-200 frames)
  - Card dimensions (mm)
  - Binding margin for proper flipbook assembly
  - Paper size (A4 or Letter)
- **Intelligent PDF Generation**:
  - 6-up layout (6 frames per sheet)
  - Automatic grid selection (3×2, 2×3, 1×6, or 6×1)
  - Crop marks for easy cutting
  - Sequence numbers on each card
  - Binding margin support
- **Interactive Preview**: Realistic page-flip animation with play/pause and speed controls
- **Print-Ready Output**: 300 DPI PDFs optimized for professional printing

## 🏗️ Architecture

### Backend
- **Framework**: Spring Boot 3.2 (Java 21)
- **Database**: PostgreSQL 15 with Flyway migrations
- **Video Processing**: FFmpeg/FFprobe CLI integration
- **PDF Generation**: Apache PDFBox 3.0
- **Storage**: Local filesystem (production-ready for S3 migration)

### Frontend
- **Framework**: React 18 with Vite
- **Routing**: React Router DOM
- **API Client**: Axios
- **Flipbook Animation**: page-flip library
- **Styling**: Modern CSS with gradients and animations

### Infrastructure
- **Containerization**: Docker Compose
- **Services**: PostgreSQL, Spring Boot backend, Nginx-served frontend

## 📋 Prerequisites

### For Docker Deployment (Recommended)
- Docker Desktop or Docker Engine (20.10+)
- Docker Compose (2.0+)

### For Local Development
- Java 21 (OpenJDK or Oracle JDK)
- Maven 3.9+
- Node.js 20+
- PostgreSQL 15+
- FFmpeg and FFprobe installed and in PATH

## 🚀 Quick Start with Docker

1. **Clone the repository**
   ```bash
   cd /Users/calculated/flipbook
   ```

2. **Start all services**
   ```bash
   docker-compose up --build
   ```

3. **Access the application**
   - Frontend: http://localhost:3000
   - Backend API: http://localhost:8080/api

4. **Stop services**
   ```bash
   docker-compose down
   ```

## 💻 Local Development Setup

### Backend Setup

1. **Install FFmpeg** (if not already installed)
   ```bash
   # macOS
   brew install ffmpeg
   
   # Ubuntu/Debian
   sudo apt-get install ffmpeg
   
   # Windows
   # Download from https://ffmpeg.org/download.html
   ```

2. **Start PostgreSQL**
   ```bash
   # Using Docker
   docker run --name flipbook-postgres -e POSTGRES_DB=flipbook -e POSTGRES_USER=flipbook -e POSTGRES_PASSWORD=flipbook -p 5432:5432 -d postgres:15-alpine
   ```

3. **Run the backend**
   ```bash
   cd backend
   mvn clean install
   mvn spring-boot:run
   ```

   The backend will start on http://localhost:8080

### Frontend Setup

1. **Install dependencies**
   ```bash
   cd frontend
   npm install
   ```

2. **Start development server**
   ```bash
   npm run dev
   ```

   The frontend will start on http://localhost:3000

## 🧪 Running Tests

### Backend Tests
```bash
cd backend
mvn test
```

Key test files:
- `PdfGenerationServiceTest.java` - Tests PDF layout calculation logic
- `FrameExtractionServiceTest.java` - Tests frame timestamp distribution

## 📁 Project Structure

```
flipbook/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/flipbook/
│   │   │   │   ├── config/          # Configuration classes
│   │   │   │   ├── controller/      # REST controllers
│   │   │   │   ├── dto/             # Data transfer objects
│   │   │   │   ├── exception/       # Custom exceptions
│   │   │   │   ├── model/           # JPA entities
│   │   │   │   ├── repository/      # JPA repositories
│   │   │   │   └── service/         # Business logic
│   │   │   └── resources/
│   │   │       ├── db/migration/    # Flyway SQL migrations
│   │   │       └── application.yml  # Application config
│   │   └── test/                    # Unit tests
│   ├── Dockerfile
│   └── pom.xml
├── frontend/
│   ├── src/
│   │   ├── components/              # React components
│   │   ├── pages/                   # Page components
│   │   ├── services/                # API client
│   │   ├── styles/                  # CSS files
│   │   ├── App.jsx                  # Main app component
│   │   └── main.jsx                 # Entry point
│   ├── Dockerfile
│   ├── nginx.conf
│   ├── package.json
│   └── vite.config.js
└── docker-compose.yml
```

## 🔧 Configuration

### Backend Configuration (`application.yml`)

Key settings:
- `flipbook.storage.base-path`: Storage location for videos/frames/PDFs
- `flipbook.ffmpeg.ffmpeg-path`: Path to ffmpeg executable
- `flipbook.processing.max-frame-count`: Maximum frames allowed (default: 200)
- `flipbook.pdf.cards-per-sheet`: Fixed at 6 for optimal printing

### Environment Variables

For Docker deployment:
- `DB_HOST`: PostgreSQL host (default: postgres)
- `DB_PORT`: PostgreSQL port (default: 5432)
- `DB_NAME`: Database name (default: flipbook)
- `DB_USER`: Database user (default: flipbook)
- `DB_PASSWORD`: Database password (default: flipbook)
- `STORAGE_PATH`: File storage path (default: ./storage)

## 🎯 API Endpoints

### Videos
- `POST /api/videos` - Upload video (multipart/form-data)
- `GET /api/videos/{id}` - Get video metadata
- `GET /api/videos/{id}/stream` - Stream video file

### Jobs
- `POST /api/videos/{videoId}/jobs` - Create processing job
- `GET /api/jobs/{id}` - Get job status and results
- `GET /api/jobs/{id}/pdf` - Download PDF
- `GET /api/jobs/{id}/frames` - List frame thumbnails

### Assets
- `GET /api/assets/{id}` - Get frame/thumbnail image

## 🔒 Security Features

- **File Validation**: MIME type checking, size limits (100MB)
- **Filename Sanitization**: Prevents path traversal attacks
- **Command Injection Prevention**: Safe FFmpeg command execution
- **Input Validation**: Bean validation on all request DTOs
- **CORS Configuration**: Configurable cross-origin settings

## 🎨 Design Decisions

### PDF Layout Algorithm
The system automatically selects the optimal 6-up grid layout:
1. Calculates available space on paper (minus margins)
2. Tests all possible 6-card grids: 3×2, 2×3, 1×6, 6×1
3. Selects the layout that fits best and is most balanced
4. Falls back to 2×3 if no layout fits perfectly

### Frame Extraction Strategy
- **Even Distribution**: Frames are extracted at evenly-spaced intervals
- **Margin Handling**: Skips first/last 2% to avoid black frames
- **Aspect Ratio**: Maintains original aspect ratio with letterboxing
- **Quality**: 300 DPI target for print quality

### Binding Margin
- Reserved space on the left edge of each card
- Prevents important content from being hidden when bound
- Adjustable from 0-50mm

## ⚠️ Constraints & Limitations

- **Max Upload Size**: 100MB per video
- **Frame Count**: 10-200 frames per job
- **Card Dimensions**: 10-200mm width/height
- **Supported Formats**: mp4, mov, avi
- **Processing**: Synchronous (not queued in this version)
- **Storage**: Local filesystem (not cloud-ready)
- **Authentication**: None (single-user mode)

## 🚀 Future Improvements

### High Priority
- [ ] Async job queue (RabbitMQ/Redis) for concurrent processing
- [ ] S3/cloud storage integration
- [ ] User authentication and multi-tenancy
- [ ] Job history and management dashboard

### Medium Priority
- [ ] Smart frame selection (detect scene changes, motion)
- [ ] Custom frame selection (manual picking)
- [ ] Batch processing (multiple videos)
- [ ] Email notifications on job completion
- [ ] Video trimming before processing

### Nice to Have
- [ ] AI-powered frame enhancement
- [ ] Custom branding/watermarks
- [ ] Multiple export formats (GIF, sprite sheet)
- [ ] Mobile app
- [ ] Social sharing features

## 🐛 Troubleshooting

### FFmpeg not found
```
Error: Cannot run program "ffmpeg"
Solution: Install FFmpeg and ensure it's in your PATH
```

### Database connection failed
```
Error: Connection refused to localhost:5432
Solution: Ensure PostgreSQL is running and credentials are correct
```

### Out of memory during processing
```
Error: Java heap space
Solution: Increase JVM memory: java -Xmx2g -jar app.jar
```

### PDF generation fails
```
Error: Failed to load image
Solution: Check that frames were extracted successfully in storage/frames/
```

## 📄 License

This project is provided as-is for educational and commercial use.

## 🙏 Acknowledgments

- **Apache PDFBox** - PDF generation
- **FFmpeg** - Video processing
- **page-flip** - Flipbook animation library
- **Spring Boot** - Backend framework
- **React** - Frontend framework

---

**Built with ❤️ for flipbook enthusiasts**
