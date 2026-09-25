#!/bin/bash

# Script to install a desktop entry and JAR for a Java application
# Author: Grok/bentzn
# Adapted for MarkdownViewer by Claude/bentzn

# Configuration parameters
APP_NAME="MarkdownViewer"
JAR_VERSION="0.0.1-SNAPSHOT"
JAR_NAME="markdown-viewer-$JAR_VERSION.jar"
APP_COMMENT="Markdown viewer"

# General paths (nothing to change here unless customizing install locations)
APP_CATEGORIES="Utility"
STARTUP_WM_CLASS="$APP_NAME"
INSTALL_DIR="/usr/local/bin"
ICON_DIR="/usr/share/icons/hicolor/64x64/apps"
DESKTOP_DIR="$HOME/.local/share/applications"
JAR_SOURCE="target/$JAR_NAME"
ICON_NAME="icon.png"
ICON_SOURCE="src/main/resources/$ICON_NAME"
DESKTOP_FILE="$DESKTOP_DIR/$APP_NAME.desktop"

# NOTHING TO CHANGE BELOW

cd "$(dirname "$0")"
mvn clean package

# Check if running as root (avoid this)
if [ "$(id -u)" -eq 0 ]; then
    echo "Error: Do not run this script as root or with sudo. Run as your user."
    exit 1
fi

# Check if JAR exists
if [ ! -f "$JAR_SOURCE" ]; then
    echo "Error: $JAR_SOURCE not found. Please build the project with 'mvn package' first."
    exit 1
fi

# Check if icon exists
if [ ! -f "$ICON_SOURCE" ]; then
    echo "Error: $ICON_SOURCE not found. Please ensure the icon file exists in src/main/resources."
    exit 1
fi

# Copy JAR to INSTALL_DIR
sudo mkdir -p "$INSTALL_DIR"
sudo cp "$JAR_SOURCE" "$INSTALL_DIR/$JAR_NAME"
sudo chmod 755 "$INSTALL_DIR/$JAR_NAME"
echo "Installed $JAR_NAME to $INSTALL_DIR"

# Copy icon to ICON_DIR for desktop entry
sudo mkdir -p "$ICON_DIR"
sudo cp "$ICON_SOURCE" "$ICON_DIR/$APP_NAME.png"
sudo chmod 644 "$ICON_DIR/$APP_NAME.png"
echo "Installed icon to $ICON_DIR for desktop entry"

# Ensure desktop applications directory exists
mkdir -p "$DESKTOP_DIR"

# Create or update desktop entry
cat > "$DESKTOP_FILE" << EOF
[Desktop Entry]
Version=1.0
Type=Application
Name=$APP_NAME
Comment=$APP_COMMENT
Exec=java -jar $INSTALL_DIR/$JAR_NAME %f
Icon=$APP_NAME
Terminal=false
Categories=$APP_CATEGORIES;
MimeType=text/markdown;text/x-markdown;
StartupWMClass=$STARTUP_WM_CLASS
EOF

# Set permissions for desktop file
chmod 644 "$DESKTOP_FILE"

# Verify desktop file creation
if [ -f "$DESKTOP_FILE" ]; then
    echo "Desktop entry created/updated at $DESKTOP_FILE"
else
    echo "Error: Failed to create desktop entry at $DESKTOP_FILE"
    exit 1
fi

# Install update-desktop-database if missing
if ! command -v update-desktop-database >/dev/null 2>&1; then
    echo "Installing desktop-file-utils..."
    sudo apt update
    sudo apt install -y desktop-file-utils
fi

# Update desktop database
update-desktop-database "$DESKTOP_DIR" || echo "Warning: Failed to update desktop database"

# Update icon cache
sudo gtk-update-icon-cache /usr/share/icons/hicolor -f || echo "Warning: Failed to update icon cache"

echo "Installation complete. Launch $APP_NAME from your application menu or with 'java -jar $INSTALL_DIR/$JAR_NAME <file>'"