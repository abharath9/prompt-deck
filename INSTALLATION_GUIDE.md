# Prompt Deck Plugin - Installation Guide for Teammates

## Prerequisites

### System Requirements
- **IntelliJ IDEA 2024.2 or later** (Community or Ultimate Edition)
- **Java 17+ runtime** (check with `java -version`)
- **Internet connection** (for optional external integrations)

## Installation Steps

### Method 1: Install from Intellij IDE Marketplace
![intellij-marketplace.png](docs/images/intellij-marketplace.png)

### Method 2: Install from ZIP (Recommended)
1. Download the `Prompt-Deck-1.0.0.zip` file
2. Open IntelliJ IDEA
3. Go to **Settings/Preferences** → **Plugins**
4. Click the **⚙️ gear icon** → **Install Plugin from Disk...**
5. Select the `Prompt-Deck-1.0.0.zip` file
6. Click **OK** and restart IntelliJ IDEA

### Method 3: Manual JAR Installation
1. Extract the ZIP file to get the plugin JAR
2. Copy the JAR to your IntelliJ plugins directory:
   - **macOS:** `~/Library/Application Support/JetBrains/IntelliJIdea{VERSION}/plugins/`
   - **Windows:** `%APPDATA%\JetBrains\IntelliJIdea{VERSION}\plugins\`
   - **Linux:** `~/.local/share/JetBrains/IntelliJIdea{VERSION}/plugins/`
3. Restart IntelliJ IDEA

## After Installation

### 1. Verify Installation
- Look for the **Prompt Deck** tool window on the right side of IntelliJ
- Check **Settings** → **Plugins** to confirm Prompt Deck is enabled

### 2. Basic Usage
- The plugin works immediately with built-in templates
- Click any use case card to generate prompts
- No additional configuration required for basic functionality

## Optional Enhancements

### GitHub Copilot Integration (Recommended)
- Install **GitHub Copilot plugin** from JetBrains Marketplace
- Prompt Deck will automatically detect and integrate with Copilot
- Enables seamless prompt execution in Copilot chat

### Advanced Features (Optional)
- **Langfuse Server:** For enterprise prompt management
- **GitHub Copilot:** For enhanced AI-powered code assistance

## Configuration

### First-Time Setup
1. Open the **Prompt Deck** tool window (right sidebar)
2. Click **Config** button to set up Langfuse integration if desired
3. Basic templates work without any configuration

### Langfuse Configuration (Optional)
- Click **Config** in Prompt Deck panel
- Enter your Langfuse server details
- Provides advanced prompt template management

## Troubleshooting

### Plugin Not Visible
- Check **Settings** → **Plugins** → ensure Prompt Deck is enabled
- Restart IntelliJ IDEA
- Verify IntelliJ version is 2024.2 or later

### Java Version Issues
- Run `java -version` to verify Java 17+
- Update Java if needed
- Restart IntelliJ after Java update

### Permission Issues
- Ensure you have write permissions to IntelliJ plugins directory
- Try running IntelliJ as administrator (Windows) or with sudo (Linux/Mac)

## Features Overview

### Visual Use Case Cards
- **Data Validation:** Quality checks, null/duplicate detection
- **ETL Implementation:** Pipeline generation, data transformation
- **Data Analysis:** Statistical summaries, trend identification
- **Documentation:** Automated documentation generation
- **Testing:** Test case generation and validation
- **Migration:** Database/schema migration assistance

### Key Benefits
- Click icons instead of writing prompts manually
- Consistent, reusable prompt templates
- Dynamic input forms for variables
- Professional AI workflow integration

## Support
 of 
For issues or questions:
- **Email:** abharath9@gmail.com
- **Internal:** Contact the Prompt Deck development team
- **Documentation:** Check USER_GUIDE.md for detailed usage instructions

---

**Version:** 1.0.0  
**Compatible with:** IntelliJ IDEA 2024.2 - 2025.3  
**Last Updated:** September 15, 2025
