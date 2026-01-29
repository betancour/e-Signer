# e-Signer Development Quick Reference

## Quick Start

### 1. Initial Setup
```bash
cd e-signer-parent
mvn clean install
```

### 2. Run the Application
```bash
mvn javafx:run -pl e-signer-ui
```

### 3. Run Tests
```bash
mvn test
mvn test -pl e-signer-core  # Core tests only
```

### 4. Build Distribution JAR
```bash
mvn clean package -DskipTests
# Find JAR in: e-signer-ui/target/e-signer-ui-1.0.0-SNAPSHOT.jar
```

## Project Structure at a Glance

```
e-signer-core/       → Business logic (PDF, Crypto, Services)
e-signer-ui/         → JavaFX UI layer
pom.xml              → Parent POM (dependency management)
README.md            → User documentation
PROJECT_STRUCTURE.md → Detailed architecture guide
```

## Adding New Dependencies

1. Open `e-signer-parent/pom.xml`
2. Add to `<dependencyManagement>` section with version
3. Reference in module `pom.xml` WITHOUT version
4. Example:
   ```xml
   <!-- In parent pom.xml -->
   <dependency>
       <groupId>some.group</groupId>
       <artifactId>some-artifact</artifactId>
       <version>1.0.0</version>
   </dependency>

   <!-- In module pom.xml -->
   <dependency>
       <groupId>some.group</groupId>
       <artifactId>some-artifact</artifactId>
   </dependency>
   ```

## Module Dependency Rules

- **e-signer-core**: NO dependencies on e-signer-ui
- **e-signer-ui**: CAN depend on e-signer-core
- **Parent POM**: Only aggregates, no code

## Java Packages Structure

### Core Module (e-signer-core)
```
com.company.esigner.core
├── model         → Data objects, POJOs, records
├── service       → Business logic, orchestration
├── crypto        → PKCS#11, signature algorithms
├── exception     → Custom exception classes
└── util          → Helper utilities
```

### UI Module (e-signer-ui)
```
com.company.esigner.ui
├── application   → ESignerApplication (entry point)
├── controller    → FXML controllers
└── view          → Custom UI components
```

## Important Files and Their Purposes

| File | Purpose |
|------|---------|
| `pom.xml` (parent) | Centralized dependency & plugin management |
| `e-signer-core/pom.xml` | Core module dependencies |
| `e-signer-ui/pom.xml` | UI module + JavaFX setup |
| `module-info.java` | JPMS module declarations |
| `application.properties` | Runtime configuration |
| `logback.xml` | Logging setup |
| `styles.css` | JavaFX theming |
| `*.fxml` | UI layout definitions |
| `*Controller.java` | FXML controller logic |

## PKCS#11 Token Configuration

Token config templates are in: `e-signer-core/src/main/resources/pkcs11/`

**Pre-configured:**
- `etoken.cfg` → SafeNet eToken
- `nitgen.cfg` → Nitgen tokens
- `gemalto.cfg` → Gemalto/SafeNet
- `yubikey.cfg` → Yubico YubiKey

**To add new token:**
1. Copy an existing `.cfg` file
2. Update library path for your platform
3. Update `TokenService` to load it

## FXML View Files

Located in: `e-signer-ui/src/main/resources/fxml/`

| FXML File | Controller | Purpose |
|-----------|-----------|---------|
| `main-view.fxml` | MainWindowController | Main window |
| `token-selector.fxml` | TokenSelectorController | Token selection |
| `document-selector.fxml` | DocumentSelectorController | File browser |
| `signature-designer.fxml` | SignatureDesignerController | Signature editor |
| `preview-pane.fxml` | PreviewController | PDF preview |
| `batch-progress.fxml` | BatchSigningController | Batch status |
| `settings.fxml` | SettingsController | Preferences |

## CSS Classes and Styling

Main stylesheet: `e-signer-ui/src/main/resources/css/styles.css`

**Available CSS Classes:**
- `.primary` → Primary action button
- `.accent` → Accent/secondary action
- `.danger` → Delete/destructive action
- `.success` → Confirm/success state
- `.header-pane` → Header section
- `.content-pane` → Main content area
- `.footer-pane` → Footer/status area
- `.status-success` / `.status-error` / `.status-warning` / `.status-info` → Status indicators

**Apply to FXML:**
```xml
<Button text="Sign" styleClass="primary" />
<Label text="Success!" styleClass="status-success" />
```

## Logging Configuration

**Config File:** `e-signer-core/src/main/resources/logback.xml`

**Default Log Output:**
- Console: All INFO and above
- File: `./logs/e-signer.log` (rolling daily, max 10MB per file)

**Change Log Level for a Package:**
```xml
<logger name="com.company.esigner.crypto" level="DEBUG" />
```

## Application Configuration

**Config File:** `e-signer-core/src/main/resources/application.properties`

**Key Settings:**
```properties
# Signature algorithm
signature.default.algorithm=SHA-256

# Batch settings
batch.maxConcurrentSignings=1
batch.retryAttempts=3

# Token settings
token.pinCacheTimeout=300000

# Logging
logging.level=INFO
```

## Testing

### Unit Tests Structure (when created)
```
e-signer-core/src/test/java/
  └── com/company/esigner/core/
      ├── model/*Test.java
      ├── service/*Test.java
      ├── crypto/*Test.java
      └── util/*Test.java

e-signer-ui/src/test/java/
  └── com/company/esigner/ui/
      ├── controller/*Test.java
      └── view/*Test.java
```

### Run Specific Test
```bash
mvn test -Dtest=TokenServiceTest
mvn test -Dtest=*Crypto*
```

## Java Modules (JPMS)

**Core Module Declaration** (`e-signer-core/src/main/java/module-info.java`):
```java
module com.company.esigner.core {
    exports com.company.esigner.core.model;
    exports com.company.esigner.core.service;
    // ... other exports
    requires org.apache.pdfbox;
    // ... other requires
}
```

**UI Module Declaration** (`e-signer-ui/src/main/java/module-info.java`):
```java
module com.company.esigner.ui {
    requires com.company.esigner.core;
    requires javafx.controls;
    requires javafx.fxml;
    // ... other requires
    opens com.company.esigner.ui.controller to javafx.fxml;
    // Required for FXML reflection
}
```

## Coding Standards

### Package Organization
- One logical concern per package
- Package names match directory structure
- Always include `package-info.java` with documentation

### Naming Conventions
- Classes: `PascalCase`
- Methods: `camelCase`
- Constants: `UPPER_SNAKE_CASE`
- Packages: `lowercase.with.dots`

### Documentation
- Add `package-info.java` to each package
- Document public classes and methods
- Explain non-obvious algorithm choices

### Error Handling
- Use custom exceptions from `core.exception` package
- Include root cause in exception messages
- Log errors at appropriate levels

## Common Development Tasks

### Add New Service
1. Create class in `e-signer-core/src/main/java/com/company/esigner/core/service/`
2. Follow naming: `*Service`
3. Inject dependencies
4. Document with Javadoc
5. Add tests in parallel test structure

### Add New FXML View
1. Create `.fxml` file in `e-signer-ui/src/main/resources/fxml/`
2. Create corresponding `*Controller` class in UI module
3. Use CSS classes for styling
4. Add controller methods with `@FXML` annotations

### Add New Configuration Option
1. Add property to `application.properties`
2. Create configuration class in core module
3. Load via `ConfigurationService`
4. Use in appropriate service

### Add Support for New Token Vendor
1. Create `newvendor.cfg` in `pkcs11/` directory
2. Update `TokenService` to detect/load it
3. Add tests with mock token
4. Document in README

## Maven Commands Reference

| Command | Purpose |
|---------|---------|
| `mvn clean` | Remove build artifacts |
| `mvn compile` | Compile source code |
| `mvn test` | Run unit tests |
| `mvn package` | Build JAR files |
| `mvn install` | Install to local repository |
| `mvn javafx:run -pl e-signer-ui` | Run application |
| `mvn dependency:tree` | Show dependency tree |
| `mvn versions:display-updates` | Check for library updates |

## Troubleshooting

### Module not found errors
```bash
mvn clean install -U  # Update snapshots
```

### JavaFX runtime components missing
```bash
mvn clean javafx:run -pl e-signer-ui
```

### Tests failing with token errors
- Use mock objects in tests (no real token needed)
- Mock `Pkcs11Provider` and `TokenManager`

### FXML controller not loading
- Ensure controller class path matches `fx:controller` attribute
- Check that controller is in opened package in `module-info.java`

## Performance Tips

### For Development
- Use `-X` flag for Maven debug output: `mvn -X clean install`
- Increase heap: `MAVEN_OPTS="-Xmx2g" mvn clean install`

### For Batch Signing
- Adjust `batch.maxConcurrentSignings` in application.properties
- Monitor memory with PDF rendering (lower DPI if needed)

## Security Considerations

1. **Token PIN**: Never log PIN values
2. **Certificate**: Validate issuer certificates
3. **Signature**: Always verify before applying
4. **Config Files**: Don't commit secrets in PKCS#11 paths
5. **Logging**: Be careful with sensitive data

## Version Management

- **Java Target**: Update `<maven.compiler.target>` in parent POM
- **JavaFX Version**: Update `<javafx.version>` in parent POM
- **Dependencies**: Update version properties in parent POM `<properties>`
- **All changes** are centralized in parent POM only

---

**Last Updated**: 2026-01-29  
**Maintained For**: Java 25 LTS + JavaFX 25 + Maven 3.8.1+
