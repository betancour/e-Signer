# e-Signer Project Structure - Complete Skeleton

## Directory Tree

```
e-signer-parent/
├── .gitignore                          # Git ignore for Java/Maven/JavaFX projects
├── README.md                           # Project documentation and build instructions
├── LICENSE                             # Apache License 2.0
├── pom.xml                             # Parent POM (aggregator, DependencyManagement, PluginManagement)
│
├── e-signer-core/                      # Core business logic module (JPMS enabled)
│   ├── pom.xml                         # Core module POM
│   ├── src/main/java/
│   │   ├── module-info.java            # Java Platform Module System descriptor
│   │   └── com/company/esigner/core/
│   │       ├── model/                  # Domain models and DTOs
│   │       │   └── package-info.java   # Package documentation
│   │       │
│   │       ├── service/                # Business logic services
│   │       │   ├── package-info.java
│   │       │   ├── TokenService                    (stub)
│   │       │   ├── PdfSignatureService            (stub)
│   │       │   ├── SvgRendererService             (stub)
│   │       │   ├── BatchSigningService            (stub)
│   │       │   ├── DocumentPreviewService         (stub)
│   │       │   └── ConfigurationService           (stub)
│   │       │
│   │       ├── crypto/                 # PKCS#11 and cryptographic operations
│   │       │   ├── package-info.java
│   │       │   ├── Pkcs11Provider                 (stub)
│   │       │   ├── TokenManager                   (stub)
│   │       │   ├── SignatureAlgorithm             (stub)
│   │       │   └── CertificateValidator           (stub)
│   │       │
│   │       ├── exception/              # Custom exception hierarchy
│   │       │   ├── package-info.java
│   │       │   ├── ESignerException                (base exception)
│   │       │   ├── TokenException                  (stub)
│   │       │   ├── CryptoException                 (stub)
│   │       │   ├── PdfException                    (stub)
│   │       │   ├── ConfigurationException          (stub)
│   │       │   └── BatchSigningException           (stub)
│   │       │
│   │       └── util/                  # Utility classes
│   │           ├── package-info.java
│   │           ├── FileUtil                       (stub)
│   │           ├── CryptoUtil                     (stub)
│   │           ├── ValidationUtil                 (stub)
│   │           ├── ResourceUtil                   (stub)
│   │           ├── DateUtil                       (stub)
│   │           └── HexUtil                        (stub)
│   │
│   └── src/main/resources/
│       ├── application.properties      # Application configuration (with Maven placeholders)
│       ├── logback.xml                 # SLF4J/Logback logging configuration
│       └── pkcs11/                     # PKCS#11 token configuration templates
│           ├── etoken.cfg              # SafeNet eToken configuration
│           ├── nitgen.cfg              # Nitgen token configuration
│           ├── gemalto.cfg             # Gemalto token configuration
│           └── yubikey.cfg             # YubiKey configuration
│
├── e-signer-ui/                        # JavaFX user interface module (JPMS enabled)
│   ├── pom.xml                         # UI module POM
│   ├── src/main/java/
│   │   ├── module-info.java            # Java Platform Module System descriptor
│   │   └── com/company/esigner/ui/
│   │       ├── application/            # JavaFX Application entry point
│   │       │   ├── package-info.java
│   │       │   └── ESignerApplication              (stub)
│   │       │
│   │       ├── controller/             # FXML controllers (MVVM pattern)
│   │       │   ├── package-info.java
│   │       │   ├── MainWindowController           (stub)
│   │       │   ├── TokenSelectorController        (stub)
│   │       │   ├── DocumentSelectorController     (stub)
│   │       │   ├── SignatureDesignerController    (stub)
│   │       │   ├── PreviewController              (stub)
│   │       │   ├── BatchSigningController         (stub)
│   │       │   └── SettingsController             (stub)
│   │       │
│   │       └── view/                  # Custom UI components
│   │           ├── package-info.java
│   │           ├── Observable models and custom Nodes (stubs)
│   │           └── UI state management classes (stubs)
│   │
│   └── src/main/resources/
│       ├── fxml/                       # FXML UI definitions
│       │   ├── main-view.fxml          # Main application window
│       │   ├── token-selector.fxml     # Token selection dialog
│       │   ├── document-selector.fxml  # Document/file selection view
│       │   ├── signature-designer.fxml # SVG signature designer
│       │   ├── preview-pane.fxml       # PDF preview and signature placement
│       │   ├── batch-progress.fxml     # Batch signing progress view
│       │   └── settings.fxml           # Application settings/preferences
│       │
│       ├── css/                        # JavaFX stylesheets
│       │   └── styles.css              # Main application stylesheet (Material Design inspired)
│       │
│       └── images/                     # Icons and image resources
│           └── icons/                  # Application icons (16x16, 32x32, 48x48, etc.)
│               └── (icon files will be added during development)
```

## Module Dependency Graph

```
e-signer-parent (aggregator)
├── e-signer-core (no dependencies on other modules)
│   ├── org.apache.pdfbox:pdfbox
│   ├── org.apache.pdfbox:pdfbox-io
│   ├── org.apache.xmlgraphics:batik-all
│   ├── org.apache.commons:commons-lang3
│   ├── commons-io:commons-io
│   ├── org.slf4j:slf4j-api
│   ├── ch.qos.logback:logback-classic
│   └── [Testing] junit-jupiter, mockito
│
└── e-signer-ui (depends on e-signer-core)
    ├── com.company.esigner:e-signer-core
    ├── org.openjfx:javafx-*
    ├── org.apache.pdfbox:pdfbox (for preview)
    ├── org.apache.commons:commons-lang3
    ├── org.slf4j:slf4j-api
    ├── ch.qos.logback:logback-classic
    └── [Testing] junit-jupiter, mockito
```

## Key Files Overview

### Parent POM (e-signer-parent/pom.xml)
- **Aggregator** of two modules
- **Properties** section with Java 25, JavaFX 25, and all transitive dependency versions
- **DependencyManagement** section centralizing all dependencies:
  - JavaFX controls, fxml, graphics, swing
  - PDFBox 3.1.0
  - Batik 1.18
  - Commons utilities
  - Logging (SLF4J + Logback)
  - Testing (JUnit 5, Mockito)
- **PluginManagement** section for:
  - Maven Compiler Plugin (Java 25)
  - Maven JAR Plugin
  - Maven Surefire Plugin
  - Maven Failsafe Plugin
  - JavaFX Maven Plugin
  - Maven Shade Plugin

### Core Module POM (e-signer-core/pom.xml)
- Parent reference to e-signer-parent
- Dependencies (without versions - inherited from parent DependencyManagement):
  - PDFBox, Batik, Commons, Logging, Testing
- Build configuration:
  - Compiler plugin settings
  - JAR plugin with manifest
  - Resource filtering for properties and config files
  - Surefire for unit tests

### UI Module POM (e-signer-ui/pom.xml)
- Parent reference to e-signer-parent
- Dependency on e-signer-core
- JavaFX dependencies (all variants)
- Build configuration:
  - Compiler plugin settings
  - JAR plugin with main class manifest entry
  - JavaFX Maven Plugin for running the app
  - Surefire for unit tests
  - Resource filtering for properties and YAML

### module-info.java Files
- **Core module-info.java**:
  - Exports: model, service, crypto, exception, util packages
  - Requires: java.base, java.logging, java.security.jgss
  - Requires: PDFBox, Commons, Batik, SLF4J, Logback modules

- **UI module-info.java**:
  - Requires: com.company.esigner.core
  - Requires: JavaFX modules (base, controls, fxml, graphics, swing)
  - Requires: PDFBox, Commons, Logging
  - Exports: application, controller, view packages
  - Opens: application, controller, view for FXML reflection

### Configuration Files
- **application.properties**: App settings, signature config, batch parameters
- **logback.xml**: Logging levels, file rotation, pattern formatting
- **pkcs11/*.cfg**: PKCS#11 provider configuration for different tokens
- **styles.css**: Material Design-inspired JavaFX stylesheet
- **FXML templates**: Placeholder UI definitions for all main screens

### Documentation Files
- **README.md**: Build instructions, feature list, architecture overview
- **.gitignore**: Comprehensive Java/Maven/JavaFX exclusions
- **LICENSE**: Apache License 2.0

## Java Package Organization

### Core Module Packages

**com.company.esigner.core.model**
- PDF document representations
- Signature metadata objects
- Configuration data objects
- Token information DTOs
- Batch job metadata

**com.company.esigner.core.service**
- TokenService: PKCS#11 token detection and management
- PdfSignatureService: PDF signing operations
- SvgRendererService: SVG-to-image conversion
- BatchSigningService: Batch operation orchestration
- DocumentPreviewService: PDF preview/rendering
- ConfigurationService: App settings management

**com.company.esigner.core.crypto**
- Pkcs11Provider: PKCS#11 initialization
- TokenManager: Token session management
- SignatureAlgorithm: Algorithm selection and initialization
- CertificateValidator: Certificate chain validation
- HashComputation: Hash generation for signatures

**com.company.esigner.core.exception**
- ESignerException: Base unchecked exception
- TokenException: Token operation failures
- CryptoException: Cryptographic operation failures
- PdfException: PDF manipulation failures
- ConfigurationException: Config load/validation failures
- BatchSigningException: Batch operation failures

**com.company.esigner.core.util**
- FileUtil: File I/O operations
- CryptoUtil: Cryptographic helper functions
- ValidationUtil: Input validation and sanitization
- ResourceUtil: Classpath resource loading
- DateUtil: Date and time formatting
- HexUtil: Hexadecimal encoding/decoding

### UI Module Packages

**com.company.esigner.ui.application**
- ESignerApplication: Main JavaFX Application class
- Application lifecycle management
- Scene and stage configuration
- Theme initialization

**com.company.esigner.ui.controller**
- MainWindowController: Main window orchestration
- TokenSelectorController: Token selection and PIN entry
- DocumentSelectorController: File selection and management
- SignatureDesignerController: SVG signature creation
- PreviewController: PDF preview and signature placement
- BatchSigningController: Batch operation monitoring
- SettingsController: Preferences/configuration UI

**com.company.esigner.ui.view**
- Custom JavaFX Node implementations
- Observable models for MVVM binding
- UI state management classes
- Reusable UI components

## Build and Execution

### Build Commands
```bash
# Full build with all modules
mvn clean install

# Build only core
mvn clean install -pl e-signer-core

# Build only UI (requires core)
mvn clean install -pl e-signer-ui

# Run tests
mvn test

# Run application
mvn javafx:run -pl e-signer-ui
```

### Maven Profiles (Optional, for future)
- `native`: Prepares project for GraalVM native image compilation
- `integration-tests`: Runs integration tests with real tokens
- `deployment`: Package for distribution

## Standards and Best Practices Implemented

1. **JPMS (Java Platform Module System)**
   - All packages have module-info.java
   - Clear module boundaries and dependencies
   - Preparation for GraalVM native images

2. **Maven Best Practices**
   - Standard directory layout (src/main/java, src/main/resources, src/test/java)
   - DependencyManagement for version consistency
   - PluginManagement for consistent plugin configuration
   - Module aggregation with parent POM

3. **Clean Architecture**
   - Core module is UI-agnostic
   - Clear separation of concerns
   - Services as business logic facade
   - Exception hierarchy for error handling

4. **Domain-Driven Design**
   - Package structure reflects domain concepts
   - Model, Service, Exception organization
   - Utility packages for cross-cutting concerns

5. **JavaFX Best Practices**
   - FXML for declarative UI
   - CSS for styling
   - MVVM pattern with controllers
   - Observable models for reactive binding

6. **Security**
   - PKCS#11 abstraction for token operations
   - Certificate validation
   - Hash computation for integrity
   - Secure resource configuration

7. **Java 25 LTS Features (Ready for Implementation)**
   - Records for immutable data objects
   - Sealed classes for exception hierarchy
   - Pattern matching in switch statements
   - Text blocks for multi-line strings
   - Virtual threads (if needed for batch operations)

## Future Development Considerations

1. **Service Layer Expansion**
   - Add service interfaces for better testing
   - Implement dependency injection (Spring or manual)
   - Add caching layer for token detection

2. **Testing Structure**
   - Add src/test/java mirrors for each package
   - Integration tests for real token operations
   - UI testing with TestFX framework

3. **Internationalization**
   - Add src/main/resources/i18n/ with resource bundles
   - Support multiple languages in UI

4. **GraalVM Native Image**
   - Add build configuration in parent POM
   - Create native-image.properties files
   - Configure reflection configuration

5. **Documentation**
   - Add architecture documentation
   - Create developer guide
   - API documentation with Javadoc

## Configuration Customization Points

1. **Token Support**: Add new PKCS#11 cfg files for additional token vendors
2. **Signature Appearance**: Customize styles.css for branding
3. **Batch Processing**: Adjust concurrency in application.properties
4. **Logging**: Modify logback.xml for different log levels/outputs
5. **PDF Rendering**: Configure page DPI and compression settings

---

**Generated**: 2026-01-29  
**Java Version Target**: JDK 25 LTS  
**JavaFX Version**: 25  
**Build Tool**: Maven 3.8.1+  
**License**: Apache License 2.0
