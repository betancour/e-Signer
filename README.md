# e-Signer

A modern, cross-platform JavaFX desktop application for digitally signing PDF documents using USB tokens and smart cards (PKCS#11).

## Features

- **Cross-Platform Support**: Windows, macOS, and Linux
- **Digital Signatures**: PKCS#11-based signing with USB tokens and smart cards (eToken, Nitgen, Gemalto, YubiKey, etc.)
- **Custom Visible Signatures**: SVG-based signature rendering with customizable appearance
- **Hash & Legal Disclaimer**: Automatically computes and displays SHA-256/512 hash and legal text in signatures
- **PDF Preview**: Built-in PDF viewer with page navigation and zoom
- **Batch Signing**: Sign multiple documents in one operation with progress tracking
- **Modern UI**: Clean, intuitive JavaFX interface with Material Design principles
- **GraalVM-Ready**: Project structure prepared for native image compilation

## Requirements

- **Java**: JDK 25 LTS or later
- **Maven**: 3.8.1 or later
- **OpenJFX**: 25 (automatically managed by Maven)

### Platform-Specific Requirements

**Windows:**
- PKCS#11 provider libraries for your token vendor
- Visual C++ Redistributable (often included with token software)

**macOS:**
- Xcode Command Line Tools
- Token vendor PKCS#11 provider (installed via Homebrew or vendor installer)

**Linux:**
- GCC/build-essential
- Token vendor PKCS#11 provider
- libxss1 and other GTK dependencies for JavaFX

## Project Structure

```
e-signer-parent/
├── pom.xml                 # Parent POM with dependency management
├── e-signer-core/          # Core business logic and services
│   ├── src/main/java/
│   │   ├── com/company/esigner/core/
│   │   │   ├── model/      # Domain models and DTOs
│   │   │   ├── service/    # Business services (TokenService, PdfSignatureService, etc.)
│   │   │   ├── crypto/     # PKCS#11 and cryptographic operations
│   │   │   ├── exception/  # Custom exceptions
│   │   │   └── util/       # Utility classes
│   │   └── module-info.java
│   ├── src/main/resources/
│   │   ├── pkcs11/         # PKCS#11 configuration templates
│   │   ├── application.properties
│   │   └── logback.xml
│   └── pom.xml
├── e-signer-ui/            # JavaFX user interface
│   ├── src/main/java/
│   │   ├── com/company/esigner/ui/
│   │   │   ├── application/  # Main application entry point
│   │   │   ├── controller/   # FXML controllers
│   │   │   └── view/         # Custom UI components
│   │   └── module-info.java
│   ├── src/main/resources/
│   │   ├── fxml/             # FXML UI definitions
│   │   ├── css/              # Stylesheets
│   │   └── images/           # Icons and images
│   └── pom.xml
├── .gitignore
├── README.md
└── LICENSE
```

## Building

### Build the entire project:

```bash
cd e-signer-parent
mvn clean install
```

### Build a specific module:

```bash
# Build only core
mvn clean install -pl e-signer-core

# Build only UI (requires core to be built first)
mvn clean install -pl e-signer-ui
```

### Run the application:

```bash
mvn javafx:run -pl e-signer-ui
```

Or execute the JAR directly:

```bash
java -jar e-signer-ui/target/e-signer-ui-1.0.0-SNAPSHOT.jar
```

## Running Tests

```bash
# Run all tests
mvn test

# Run tests for a specific module
mvn test -pl e-signer-core

# Run tests with coverage
mvn clean test jacoco:report
```

## Configuration

### Application Configuration

Edit `e-signer-core/src/main/resources/application.properties` to customize:
- Window size and behavior
- Signature settings (hash algorithm, visibility options)
- Batch processing parameters
- Logging levels

### PKCS#11 Token Setup

Pre-configured token templates are provided in `e-signer-core/src/main/resources/pkcs11/`:
- `etoken.cfg` - SafeNet eToken
- `nitgen.cfg` - Nitgen tokens
- `gemalto.cfg` - Gemalto/SafeNet Gemalto
- `yubikey.cfg` - Yubico YubiKey

Update paths for your platform (Windows/macOS/Linux) and token location.

## Development

### Project Architecture

The project follows **Clean Architecture** and **Domain-Driven Design** principles:

- **e-signer-core**: Contains all business logic, completely UI-independent
- **e-signer-ui**: Thin UI layer that orchestrates core services

### Coding Standards

- Use Java 25+ features (records, sealed classes, text blocks, etc.)
- Follow [Google Java Style Guide](https://google.github.io/styleguide/javaguide.html)
- Add meaningful package-info.java documentation
- Use JPMS (Java Platform Module System) modules for strong encapsulation

### Adding Dependencies

Update `e-signer-parent/pom.xml` in the `<dependencyManagement>` section to add new dependencies, then reference them (without version) in module pom.xml files.

## GraalVM Native Image

The project structure is prepared for GraalVM native image compilation. To create a native executable:

```bash
# Build and prepare for native image
mvn clean package -Pnative

# Generate native-image configuration (may require additional setup)
# See: https://www.graalvm.org/latest/reference-manual/native-image/
```

## Troubleshooting

### Token not detected:
- Verify PKCS#11 provider library is installed and path is correct
- Check token permissions (may require admin/sudo)
- Review logs in `./logs/e-signer.log`

### PDF rendering issues:
- Update Apache PDFBox to latest patch version
- Check for unsupported PDF features (encryption, newer specifications)

### JavaFX initialization errors (Linux):
- Install required GTK dependencies: `sudo apt-get install libgtk-3-0 libxss1`

## Dependencies

### Core Dependencies
- **Apache PDFBox 3.x**: PDF manipulation and signing
- **Apache Batik 1.18**: SVG rendering
- **SLF4J + Logback**: Logging framework

### UI Dependencies
- **OpenJFX 25**: JavaFX controls, FXML, and graphics

### Testing
- **JUnit 5**: Unit testing framework
- **Mockito 5.x**: Mocking framework

See `e-signer-parent/pom.xml` for complete dependency list and versions.

## License

This project is licensed under the [Apache License 2.0](LICENSE).

## Contributing

Contributions are welcome! Please follow the coding standards and ensure all tests pass before submitting pull requests.

## Support

For issues, questions, or feature requests, please open an issue on the project repository.

---

**Built with**: Java 25 LTS | JavaFX 25 | Maven | Apache PDFBox | Apache Batik

**Last Updated**: 2026-01-29
