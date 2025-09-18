# Prompt Deck

![Prompt Deck Logo](src/main/resources/icons/promptdeck-logo.svg)

## Overview

Prompt Deck is a powerful UI-driven IntelliJ IDEA plugin that transforms how developers interact with AI assistants through visual use case cards and template-based prompt generation. Instead of manually crafting prompts, developers can click intuitive icons and fill dynamic forms to generate professional, consistent prompts.

![Prompt Deck Interface](docs/images/prompt-cards.png)
![PromptPilot Interface](docs/images/prompt-card-form.png)

## Key Features

### 🎯 Visual Use Case Execution
- Click-based interface instead of manual prompt crafting
- Intuitive card-based UI in the right tool window
- Six organized categories for different development needs

![Prompt Deck Startup](docs/images/startup-page.png)

### 📝 Template Management
- Centralized prompt templates with variable substitution
- Langfuse integration for professional prompt versioning
- Dynamic input forms based on template variables

### 🔗 External Integrations
- **Langfuse**: Professional prompt management and versioning
- **GitHub Copilot**: AI-powered code assistance integration

![Langfuse Configuration](docs/images/langfuse-config.png)

### 📊 Use Case Categories

1. **Data Validation** - Automated quality checks, null/duplicate detection
2. **ETL Implementation** - Pipeline generation, data transformation logic
3. **Data Analysis** - Statistical summaries, trend identification
4. **Documentation** - Automated documentation generation
5. **Testing** - Test case generation and validation
6. **Migration** - Database/schema migration assistance

## Getting Started

### Installation
See the detailed **[Installation Guide](INSTALLATION_GUIDE.md)** for step-by-step installation instructions, troubleshooting, and platform-specific guidance.

### Usage
Once installed, refer to the comprehensive **[User Guide](USER_GUIDE.md)** for detailed instructions on how to use all features and capabilities.

**Requirements**: IntelliJ IDEA 2024.2+, Java 17+

## Compatibility

- **IntelliJ IDEA**: 2024.2 and later (Community or Ultimate Edition)
- **Platform**: All JetBrains IDEs based on IntelliJ Platform
- **Java**: JDK 17+ runtime required
- **AI Assistants**: Works with any AI assistant (GitHub Copilot recommended)

## Documentation

- **Installation Guide**: [INSTALLATION_GUIDE.md](INSTALLATION_GUIDE.md) - Setup and installation instructions
- **User Guide**: [USER_GUIDE.md](USER_GUIDE.md) - Complete usage documentation
- **Architecture**: [ARCHITECTURE.md](ARCHITECTURE.md) - Technical design and architecture
- **Changelog**: [CHANGELOG.md](CHANGELOG.md) - Version history and updates

## Development

### Building the Plugin
```bash
./gradlew build
```

### Running Development Instance
```bash
./gradlew runIde
```

### Building Distribution Package
```bash
./gradlew buildPlugin
```

## Contributing

Contributions are welcome! Please see our development guidelines and submit pull requests for improvements.

## License

See [LICENSE](LICENSE) for details.
