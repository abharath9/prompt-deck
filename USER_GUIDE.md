# Prompt Deck User Guide

**Version 1.0.0** | **Compatible with IntelliJ IDEA 2024.2+**

Prompt Deck is a visual prompt orchestration plugin for IntelliJ IDEA that integrates Langfuse prompts with AI assistants like GitHub Copilot. Click use case cards, fill variables, and get optimized prompts.

## Prerequisites

> **Installation Required**: Complete the [Installation Guide](INSTALLATION_GUIDE.md) first.

### Langfuse Configuration (Required)

Prompt Deck requires Langfuse to fetch prompt templates. No built-in templates are included.

![Langfuse Configuration](docs/images/langfuse-config.png)

#### 1. Get Your Langfuse Environment
- Set up your Langfuse instance: [Official Langfuse Documentation](https://langfuse.com/docs)

#### 2. Get API Keys
1. Open your Langfuse URL in browser
2. Login → Settings → API Keys → Create New Key
3. Copy **Public Key** and **Secret Key**

#### 3. Configure Plugin
1. **Settings → Tools → Langfuse Integration**
2. Enter URL, Public Key, Secret Key
3. **Test Connection** → **OK**

## Quick Start

### Opening Prompt Deck
- **View → Tool Windows → Prompt Deck** (or **Tools → Prompt Deck → Open Prompt Deck**)

![Prompt Deck Startup](docs/images/startup-page.png)

### Using a Prompt
1. Open Prompt Deck tool window
2. Click any use case card
3. Fill required variables
4. Click **Execute** → prompt copied to clipboard or sent to Copilot

![Prompt Cards Interface](docs/images/prompt-cards.png)
![Prompt Cards Interface](docs/images/prompt-card-form.png)

## Use Case Categories

- **Data Validation**: Quality checks, null detection, duplicates
- **ETL Implementation**: Pipeline generation, transformations  
- **Data Analysis**: Statistical analysis, visualizations
- **Documentation**: Auto-generated technical docs
- **Testing**: Test case creation, validation
- **Migration**: Database/schema migrations

## AI Assistant Integration

- **Primary**: GitHub Copilot Chat (auto-detected)
- **Fallback**: Clipboard (works with ChatGPT, Claude, etc.)

## Configuration Options

### Basic Settings
**Settings → Tools → Prompt Deck Settings**
- Default AI assistant preference
- Auto-execution settings
- UI preferences

### Langfuse Management
- Templates sync automatically from your Langfuse instance  
- Create templates in Langfuse using `{{variable_name}}` placeholders
- Use tags for categorization: `data-validation`, `etl`, `documentation`, etc.

## Troubleshooting

| Issue | Solution |
|-------|----------|
| No use case cards | Configure Langfuse connection |
| Plugin not loading | Check IntelliJ 2025.1+, restart IDE |
| Copilot not working | Plugin works independently via clipboard |
| Connection failed | Verify URL/credentials, check network |

## Template Structure (for Langfuse)

```markdown
# Template: data-validation

Analyze {{table_name}} for:
- {{validation_types}}
- Issues in {{focus_columns}}

Generate validation report.
```

**Variables**: Use `{{variable_name}}` - UI forms auto-generated

---

**Need more help?** See [README.md](README.md) for technical details.
