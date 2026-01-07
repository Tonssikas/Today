## Today

A commandline application to fetch historical events from local database or repote api

## Features

  -Fetch historical events from local database, csv or remote API
  -Display events based on category, date, description or provider (Source of the event)
  -Add new events

## Installation

### Prerequisites

- Java Development Kit (JDK) 21 or higher
- Maven (for dependency management)
- Git

### Steps

1. **Clone the repository**
   ```bash
   git clone https://github.com/Tonssikas/Today.git
   cd Today
   ```

2. **Build the project**
   ```bash
   mvn clean install
   ```

3. **Run the application**
   ```bash
   mvn exec:java
   ```

   Or, if you prefer to run the compiled JAR: 
   ```bash
   java -jar target/Today-1.0-SNAPSHOT.jar
   ```

## Usage

### Basic Commands

The application supports three main commands: 
- `addevent` - Add a new historical event to the database
- `listevents` - Display historical events with various filtering options
- `listproviders` - Show all available event providers/sources

### Running Commands
```bash
java -jar target/Today-1.0-SNAPSHOT.jar <command> [options]
```

### Examples

List all events that happened today, from all categories and all providers
```bash
java -jar target/Today-1.0-SNAPSHOT.jar listevents
```

Show all events for today's date, from all providers, which have category "society"
```bash
today listevents --category society
```

Show all events for today's date, from all providers, which have category "apple/macos" or "programming/java"
```bash
today listevents --category apple/macos,programming/java
```

Add new event to default event provider
```bash
today addevent --date 2038-01-19 --category computing/unix --description “Unix clock rolls over”
```

Add new event to a specific provider storage
```bash
today addevent --date --04-01 --category society --description “April Fools’ Day” --provider observances
```

List all providers
```bash
today listproviders
```
