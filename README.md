# VeinSmelt Plugin

VeinSmelt is a Paper plugin for **Minecraft 1.21.4** written in **Kotlin** using **Gradle**.  
It adds a custom enchantment "VeinSmelt" (auto-smelting ores) and other features.

---

## 📦 Requirements
* **Java 21** (recommended for Paper 1.21.4)
* **Paper Server 1.21.4**

---

## 🛠️ Building

1. Clone the repository:
```bash
git clone https://github.com/F1vus/VeinSmeltPlugin.git
cd veinsmelt-plugin
```

2. Build the plugin with Gradle:

On UNIX system:
```bash
./gradlew build
```

On Windows:
```bash
gradlew.bat build
```

The compiled JAR will be located in:

```
build/libs/GoodLikeTestTask-<version>-all.jar
```
---

## 🚀 Installing on a Paper Server

1. Download **Paper 1.21.4**:
   [https://papermc.io/downloads/paper](https://papermc.io/downloads/paper)

2. Open or create the `plugins` folder in your Paper server directory.

3. Copy `GoodLikeTestTask-<version>-all.jar` into the `plugins/` folder.

4. Start the server:

```bash
java -jar paper-1.21.4.jar
```
---

## ⚠️ Compatibility

* This plugin works **only on Paper**
* It automatically disables itself if run on non-Paper servers to prevent errors.

---

## 🧩 Main Commands

| Command                         | Description                             | Permission         |
| ------------------------------- | --------------------------------------- | ------------------ |
| `/rune give <player> veinsmelt` | Give a book with the custom enchantment | `rune.give`        |

---

## 🧑‍💻 Development

* **Language:** Kotlin
* **Build system:** Gradle (Kotlin DSL)
* Source code folder: `src/main/kotlin`
* Plugin configuration: `src/main/resources/plugin.yml` or `paper-plugin.yml`
  
