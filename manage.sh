#!/bin/bash
#
# Shop Management System - Management Script
# Usage: ./manage.sh [build|start|stop|restart|status|logs|clean]
#
# This script provides commands to build, start, stop, and monitor
# the Shop Management Spring Boot application.
#

set -e

# ============================================
# CONFIGURATION
# ============================================

APP_NAME="shop-management"
APP_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
JAR_FILE="${APP_DIR}/target/${APP_NAME}-0.0.1-SNAPSHOT.jar"
PID_FILE="${APP_DIR}/${APP_NAME}.pid"
LOG_DIR="/var/log/shop-app"
NOHUP_LOG="${LOG_DIR}/nohup.out"

# Java options
JAVA_OPTS="${JAVA_OPTS:--Xms512m -Xmx1024m}"

# Spring profile (default to 'default' which uses H2)
SPRING_PROFILE="${SPRING_PROFILE:-default}"

# Server port
SERVER_PORT="${SERVER_PORT:-8080}"

# ============================================
# HELPER FUNCTIONS
# ============================================

# Print colored output
print_info() {
    echo -e "\033[0;34m[INFO]\033[0m $1"
}

print_success() {
    echo -e "\033[0;32m[SUCCESS]\033[0m $1"
}

print_error() {
    echo -e "\033[0;31m[ERROR]\033[0m $1"
}

print_warning() {
    echo -e "\033[0;33m[WARNING]\033[0m $1"
}

# Check if Java is installed
check_java() {
    if ! command -v java &> /dev/null; then
        print_error "Java is not installed. Please install Java 21 or higher."
        exit 1
    fi
    
    JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
    if [ "$JAVA_VERSION" -lt 21 ]; then
        print_error "Java 21 or higher is required. Current version: $JAVA_VERSION"
        exit 1
    fi
    print_info "Java version: $JAVA_VERSION"
}

# Check if Maven is installed
check_maven() {
    if ! command -v mvn &> /dev/null; then
        print_error "Maven is not installed. Please install Maven 3.8+."
        exit 1
    fi
    print_info "Maven found: $(mvn -v | head -1)"
}

# Get the process ID
get_pid() {
    if [ -f "$PID_FILE" ]; then
        cat "$PID_FILE"
    else
        # Try to find by process name
        pgrep -f "${APP_NAME}.*\.jar" 2>/dev/null || echo ""
    fi
}

# Check if application is running
is_running() {
    local pid=$(get_pid)
    if [ -n "$pid" ] && kill -0 "$pid" 2>/dev/null; then
        return 0
    fi
    return 1
}

# Wait for application to start
wait_for_start() {
    local max_wait=60
    local counter=0
    
    print_info "Waiting for application to start..."
    
    while [ $counter -lt $max_wait ]; do
        if curl -s "http://localhost:${SERVER_PORT}/api/actuator/health" > /dev/null 2>&1; then
            return 0
        fi
        sleep 1
        counter=$((counter + 1))
        echo -n "."
    done
    
    echo ""
    return 1
}

# Create log directory if it doesn't exist
ensure_log_dir() {
    if [ ! -d "$LOG_DIR" ]; then
        print_info "Creating log directory: $LOG_DIR"
        sudo mkdir -p "$LOG_DIR"
        sudo chown $(whoami):$(whoami) "$LOG_DIR" 2>/dev/null || true
    fi
}

# ============================================
# COMMANDS
# ============================================

# Build the application
do_build() {
    print_info "Building ${APP_NAME}..."
    check_maven
    
    cd "$APP_DIR"
    
    # Clean and build
    mvn clean package -DskipTests
    
    if [ -f "$JAR_FILE" ]; then
        print_success "Build successful: $JAR_FILE"
    else
        print_error "Build failed - JAR file not found"
        exit 1
    fi
}

# Build with tests
do_build_with_tests() {
    print_info "Building ${APP_NAME} with tests..."
    check_maven
    
    cd "$APP_DIR"
    
    # Clean, test, and build
    mvn clean verify
    
    if [ -f "$JAR_FILE" ]; then
        print_success "Build successful: $JAR_FILE"
    else
        print_error "Build failed - JAR file not found"
        exit 1
    fi
}

# Start the application
do_start() {
    check_java
    ensure_log_dir
    
    if is_running; then
        print_warning "Application is already running (PID: $(get_pid))"
        exit 1
    fi
    
    if [ ! -f "$JAR_FILE" ]; then
        print_error "JAR file not found: $JAR_FILE"
        print_info "Please run './manage.sh build' first"
        exit 1
    fi
    
    print_info "Starting ${APP_NAME}..."
    print_info "Profile: ${SPRING_PROFILE}"
    print_info "Port: ${SERVER_PORT}"
    print_info "Java Options: ${JAVA_OPTS}"
    
    # Start application with nohup
    nohup java $JAVA_OPTS \
        -Dspring.profiles.active=$SPRING_PROFILE \
        -Dserver.port=$SERVER_PORT \
        -jar "$JAR_FILE" \
        > "$NOHUP_LOG" 2>&1 &
    
    # Save PID
    echo $! > "$PID_FILE"
    
    print_info "Application starting with PID: $(cat $PID_FILE)"
    
    # Wait for application to start
    if wait_for_start; then
        print_success "Application started successfully!"
        print_info "API URL: http://localhost:${SERVER_PORT}/api"
        print_info "Swagger UI: http://localhost:${SERVER_PORT}/api/swagger-ui.html"
        print_info "GraphQL: http://localhost:${SERVER_PORT}/api/graphql"
        print_info "Health: http://localhost:${SERVER_PORT}/api/actuator/health"
    else
        print_warning "Application may still be starting. Check logs with './manage.sh logs'"
    fi
}

# Stop the application
do_stop() {
    if ! is_running; then
        print_warning "Application is not running"
        rm -f "$PID_FILE"
        return 0
    fi
    
    local pid=$(get_pid)
    print_info "Stopping ${APP_NAME} (PID: $pid)..."
    
    # Try graceful shutdown first
    kill "$pid" 2>/dev/null
    
    # Wait for process to stop
    local counter=0
    while [ $counter -lt 30 ]; do
        if ! is_running; then
            rm -f "$PID_FILE"
            print_success "Application stopped successfully"
            return 0
        fi
        sleep 1
        counter=$((counter + 1))
        echo -n "."
    done
    
    echo ""
    
    # Force kill if still running
    if is_running; then
        print_warning "Application did not stop gracefully. Force killing..."
        kill -9 "$pid" 2>/dev/null
        rm -f "$PID_FILE"
    fi
    
    print_success "Application stopped"
}

# Restart the application
do_restart() {
    print_info "Restarting ${APP_NAME}..."
    do_stop
    sleep 2
    do_start
}

# Show application status
do_status() {
    print_info "Checking ${APP_NAME} status..."
    
    if is_running; then
        local pid=$(get_pid)
        print_success "Application is RUNNING (PID: $pid)"
        
        # Show memory usage
        if command -v ps &> /dev/null; then
            local mem=$(ps -o rss= -p "$pid" 2>/dev/null | awk '{printf "%.1f", $1/1024}')
            print_info "Memory usage: ${mem} MB"
        fi
        
        # Check health endpoint
        local health=$(curl -s "http://localhost:${SERVER_PORT}/api/actuator/health" 2>/dev/null)
        if [ -n "$health" ]; then
            print_info "Health: $health"
        fi
        
        return 0
    else
        print_warning "Application is STOPPED"
        return 1
    fi
}

# Show application logs
do_logs() {
    local lines="${1:-100}"
    
    if [ -f "$NOHUP_LOG" ]; then
        print_info "Showing last $lines lines of $NOHUP_LOG"
        tail -n "$lines" "$NOHUP_LOG"
    else
        print_warning "Log file not found: $NOHUP_LOG"
    fi
}

# Follow logs in real-time
do_logs_follow() {
    if [ -f "$NOHUP_LOG" ]; then
        print_info "Following logs (Ctrl+C to exit)..."
        tail -f "$NOHUP_LOG"
    else
        print_warning "Log file not found: $NOHUP_LOG"
    fi
}

# Clean build artifacts
do_clean() {
    print_info "Cleaning build artifacts..."
    
    cd "$APP_DIR"
    
    if command -v mvn &> /dev/null; then
        mvn clean
    fi
    
    rm -f "$PID_FILE"
    
    print_success "Clean complete"
}

# Show help
do_help() {
    echo "
╔═══════════════════════════════════════════════════════════════╗
║         Shop Management System - Management Script            ║
╚═══════════════════════════════════════════════════════════════╝

Usage: ./manage.sh <command> [options]

Commands:
  build          Build the application (skip tests)
  build-test     Build the application with tests
  start          Start the application
  stop           Stop the application
  restart        Restart the application
  status         Check application status
  logs [n]       Show last n lines of logs (default: 100)
  logs-follow    Follow logs in real-time
  clean          Clean build artifacts
  help           Show this help message

Environment Variables:
  SPRING_PROFILE  Spring profile to use (default: default)
  SERVER_PORT     Server port (default: 8080)
  JAVA_OPTS       Java VM options (default: -Xms512m -Xmx1024m)

Examples:
  ./manage.sh build                    # Build the application
  ./manage.sh start                    # Start with default profile
  SPRING_PROFILE=prod ./manage.sh start # Start with prod profile
  SERVER_PORT=9090 ./manage.sh start   # Start on port 9090
  ./manage.sh logs 200                 # Show last 200 log lines
  ./manage.sh logs-follow              # Follow logs real-time
"
}

# ============================================
# MAIN
# ============================================

case "${1:-help}" in
    build)
        do_build
        ;;
    build-test)
        do_build_with_tests
        ;;
    start)
        do_start
        ;;
    stop)
        do_stop
        ;;
    restart)
        do_restart
        ;;
    status)
        do_status
        ;;
    logs)
        do_logs "${2:-100}"
        ;;
    logs-follow)
        do_logs_follow
        ;;
    clean)
        do_clean
        ;;
    help|--help|-h)
        do_help
        ;;
    *)
        print_error "Unknown command: $1"
        do_help
        exit 1
        ;;
esac
