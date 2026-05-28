#!/bin/bash

# =============================================================================
# setup.sh - Project setup script for Banking Automation with Selenium BDD
# Author: Roshna Iqbal
# Usage: chmod +x setup.sh && ./setup.sh
# Supports: macOS 10.15 (Catalina) and above, Intel and Apple Silicon
# =============================================================================

set -e

GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m'

pass() { echo -e "${GREEN}[PASS]${NC} $1"; }
warn() { echo -e "${YELLOW}[WARN]${NC} $1"; }
fail() { echo -e "${RED}[FAIL]${NC} $1"; exit 1; }
info() { echo -e "${BLUE}[INFO]${NC} $1"; }

echo ""
echo "=============================================="
echo "  Banking Automation - Project Setup Script"
echo "  Author: Roshna Iqbal"
echo "=============================================="
echo ""

# ------------------------------------------------------------------------------
# Detect macOS version and architecture
# ------------------------------------------------------------------------------
MACOS_VER=$(sw_vers -productVersion)
MACOS_MAJOR=$(echo "$MACOS_VER" | cut -d'.' -f1)
ARCH=$(uname -m)   # arm64 = Apple Silicon, x86_64 = Intel

info "Detected macOS $MACOS_VER on $ARCH"

if [ "$MACOS_MAJOR" -lt 10 ]; then
    fail "macOS 10.15 or higher is required. Found: $MACOS_VER"
fi

# ------------------------------------------------------------------------------
# Step 0 - Xcode Command Line Tools (required by Homebrew)
# ------------------------------------------------------------------------------
info "Step 0: Checking Xcode Command Line Tools..."

if xcode-select -p &>/dev/null; then
    pass "Xcode Command Line Tools already installed: $(xcode-select -p)"
else
    warn "Xcode Command Line Tools not found. Installing (this is NOT the full Xcode IDE)..."
    xcode-select --install
    echo ""
    warn "A dialog opened asking you to install Command Line Tools."
    warn "Click Install, wait for it to finish, then press ENTER to continue."
    read -r
    pass "Xcode Command Line Tools installed"
fi

# ------------------------------------------------------------------------------
# Step 1 - Homebrew
# Apple Silicon Macs install Homebrew to /opt/homebrew, Intel to /usr/local
# ------------------------------------------------------------------------------
info "Step 1: Checking Homebrew..."

if ! command -v brew &>/dev/null; then
    warn "Homebrew not found. Installing..."
    /bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"

    # Add Homebrew to PATH for Apple Silicon
    if [ "$ARCH" = "arm64" ]; then
        echo 'eval "$(/opt/homebrew/bin/brew shellenv)"' >> ~/.zshrc
        eval "$(/opt/homebrew/bin/brew shellenv)"
    fi
    pass "Homebrew installed"
else
    pass "Homebrew already installed: $(brew --version | head -1)"
fi

# ------------------------------------------------------------------------------
# Step 2 - Java JDK 11+
# Uses Azul Zulu 17 LTS - supports macOS 10.15+ on Intel and Apple Silicon.
# Detects corrupt installations, removes them, and does a clean reinstall.
# ------------------------------------------------------------------------------
info "Step 2: Checking Java JDK..."

JDK_CORRUPT=false

# Check if java command exists but is broken
if command -v java &>/dev/null; then
    JAVA_TEST_OUTPUT=$(java -version 2>&1)
    JAVA_EXIT=$?
    if [ $JAVA_EXIT -ne 0 ] || echo "$JAVA_TEST_OUTPUT" | grep -qi "error\|corrupt\|invalid\|unable\|cannot"; then
        warn "Java found but appears corrupt: $JAVA_TEST_OUTPUT"
        JDK_CORRUPT=true
    else
        JAVA_VER=$(echo "$JAVA_TEST_OUTPUT" | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
        if [ "$JAVA_VER" -ge 11 ] 2>/dev/null; then
            pass "Java $JAVA_VER found and healthy - requirement met (11+)"
        else
            warn "Java $JAVA_VER is below required version 11. Reinstalling..."
            JDK_CORRUPT=true
        fi
    fi
else
    warn "Java not found."
    JDK_CORRUPT=true
fi

# Remove all corrupt or outdated JDK installations under /Library/Java/JavaVirtualMachines
if [ "$JDK_CORRUPT" = true ]; then
    warn "Removing existing JDK installations from /Library/Java/JavaVirtualMachines/..."
    JVM_DIR="/Library/Java/JavaVirtualMachines"
    if [ -d "$JVM_DIR" ] && [ "$(ls -A $JVM_DIR 2>/dev/null)" ]; then
        for jdk in "$JVM_DIR"/*/; do
            warn "Removing: $jdk"
            sudo rm -rf "$jdk"
        done
        pass "Old JDK installations removed"
    else
        info "No existing JDK installations found to remove"
    fi

    info "Installing Azul Zulu JDK 17 LTS (clean install)..."
    brew install --cask zulu@17
    pass "Azul Zulu JDK 17 installed cleanly"
fi

# Set JAVA_HOME
DETECTED_HOME=$(/usr/libexec/java_home 2>/dev/null || echo "")
if [ -n "$DETECTED_HOME" ]; then
    export JAVA_HOME="$DETECTED_HOME"
    # Update ~/.zshrc - remove old JAVA_HOME line and write fresh one
    sed -i '' '/^export JAVA_HOME/d' ~/.zshrc
    echo "export JAVA_HOME=$DETECTED_HOME" >> ~/.zshrc
    pass "JAVA_HOME set to $DETECTED_HOME"
else
    warn "Could not auto-detect JAVA_HOME. Set it manually in ~/.zshrc"
fi

# ------------------------------------------------------------------------------
# Step 3 - Apache Maven (downloaded as prebuilt binary - no Xcode needed)
# Primary:  archive.apache.org  - permanent, hosts all versions
# Fallback: dlcdn.apache.org    - CDN, only hosts the current latest
# ------------------------------------------------------------------------------
info "Step 3: Checking Apache Maven..."

MAVEN_VERSION="3.9.6"
MAVEN_DIR="$HOME/tools/apache-maven-${MAVEN_VERSION}"
MAVEN_BIN="$MAVEN_DIR/bin/mvn"
ARCHIVE_URL="https://archive.apache.org/dist/maven/maven-3/${MAVEN_VERSION}/binaries/apache-maven-${MAVEN_VERSION}-bin.tar.gz"
CDN_URL="https://dlcdn.apache.org/maven/maven-3/${MAVEN_VERSION}/binaries/apache-maven-${MAVEN_VERSION}-bin.tar.gz"

if command -v mvn &>/dev/null; then
    pass "Maven already installed: $(mvn -version 2>&1 | head -1)"
elif [ -f "$MAVEN_BIN" ]; then
    export PATH="$MAVEN_DIR/bin:$PATH"
    pass "Maven binary already present at $MAVEN_DIR"
else
    warn "Maven not found. Downloading Apache Maven ${MAVEN_VERSION} binary (no Xcode needed)..."
    mkdir -p "$HOME/tools"

    # Try archive.apache.org first (permanent URL), fall back to CDN
    if curl -fsSL "$ARCHIVE_URL" -o /tmp/maven.tar.gz 2>/dev/null; then
        pass "Downloaded from archive.apache.org"
    elif curl -fsSL "$CDN_URL" -o /tmp/maven.tar.gz 2>/dev/null; then
        pass "Downloaded from dlcdn.apache.org"
    else
        fail "Could not download Maven. Check your internet connection and try again."
    fi

    tar -xzf /tmp/maven.tar.gz -C "$HOME/tools/"
    rm /tmp/maven.tar.gz

    export PATH="$MAVEN_DIR/bin:$PATH"

    if ! grep -q "apache-maven" ~/.zshrc; then
        echo "export PATH=\"$MAVEN_DIR/bin:\$PATH\"" >> ~/.zshrc
    fi

    pass "Maven ${MAVEN_VERSION} installed at $MAVEN_DIR"
    pass "$(mvn -version 2>&1 | head -1)"
fi

# ------------------------------------------------------------------------------
# Step 4 - Google Chrome
# ------------------------------------------------------------------------------
info "Step 4: Checking Google Chrome..."

if [ -d "/Applications/Google Chrome.app" ]; then
    CHROME_VER=$("/Applications/Google Chrome.app/Contents/MacOS/Google Chrome" --version 2>/dev/null || echo "unknown version")
    pass "Google Chrome found: $CHROME_VER"
else
    warn "Google Chrome not found. Installing via Homebrew..."
    brew install --cask google-chrome
    pass "Google Chrome installed"
fi

# ------------------------------------------------------------------------------
# Step 5 - Output directories
# ------------------------------------------------------------------------------
info "Step 5: Creating output directories..."

mkdir -p target/screenshots target/cucumber-reports target/logs

pass "Directories ready: target/screenshots | target/cucumber-reports | target/logs"

# ------------------------------------------------------------------------------
# Step 6 - Download Maven dependencies
# ------------------------------------------------------------------------------
info "Step 6: Downloading Maven dependencies (first run may take a few minutes)..."

mvn clean install -DskipTests -q

pass "All Maven dependencies downloaded and project compiled"

# ------------------------------------------------------------------------------
# Step 7 - Verify test compilation
# ------------------------------------------------------------------------------
info "Step 7: Verifying test source compilation..."

mvn test-compile -q

pass "Test sources compiled successfully"

# ------------------------------------------------------------------------------
# Done
# ------------------------------------------------------------------------------
echo ""
echo "=============================================="
echo -e "${GREEN}  Setup complete! Project is ready to run.${NC}"
echo "=============================================="
echo ""
echo "  To run all tests:"
echo "    mvn clean test -DsuiteXmlFile=testng.xml"
echo ""
echo "  To run from IntelliJ:"
echo "    Right-click testng.xml -> Run as TestNG Suite"
echo ""
echo "  Reports generated at:"
echo "    target/cucumber-reports/report.html"
echo ""
