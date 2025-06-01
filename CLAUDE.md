# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build Commands

**Development Commands:**
- `./gradlew build` - Build all modules (api + engine)
- `./gradlew shadowJar` - Create fat JARs with relocated dependencies
- `./gradlew akira` - Publish to local Maven repository
- `./gradlew akiraPublish` - Publish to remote AkiraMC repositories
- `./gradlew :api:build` - Build only the API module
- `./gradlew :engine:build` - Build only the Engine module

**Requirements:**
- Java 23 with preview features enabled
- AkiraMC repository credentials (`akiraBaseUsername`, `akiraBasePassword`)

## Architecture Overview

**Multi-Module Structure:**
- **API Module**: Contains interfaces and abstract classes that define contracts
- **Engine Module**: Contains concrete implementations and game logic, depends on API module

**Core Design Pattern:**
This codebase follows an Interface-Implementation pattern where:
1. `GameAPI` class provides static facade access to all handlers
2. Each major system has a Handler interface (in API) and Engine implementation (in Engine)
3. `GameEngine` class is the main plugin entry point that implements `GameAPI.Implementation`

**Key Architectural Components:**
- **Handler Pattern**: Each system (Game, Profile, World, Module, etc.) has a dedicated handler
- **Event-Driven**: Heavy use of Bukkit events and custom game events
- **Configuration System**: MongoDB-backed with JSON serialization and custom type adapters
- **Module System**: Extensible game mode system with roles, camps, and custom mechanics
- **Scenario System**: Game modifiers that can be enabled/disabled and configured
- **Power System**: Special abilities with cooldowns, restrictions, and complex interactions

## Core Systems

**Game State Management:**
- `GameHandler` - Core game lifecycle (WAITING → PLAYING → FINISHED)
- `StartHandler` - Game startup logic and player teleportation
- `CycleHandler` - Game phase management
- `WorldHandler` - World generation, borders, and environment

**Player Systems:**
- `ProfileHandler` - Player statistics, preferences, and persistent data
- `TeamHandler` - Team formation and management
- `WhitelistHandler` - Player access control with HostMC integration

**Content Systems:**
- `ModuleHandler` - Game modes with roles, camps, and custom mechanics
- `ScenarioHandler` - Game modifiers (CutClean, NoFall, Timber, etc.)
- `ItemHandler` - Custom items and lobby/spectator tools
- `ActionBarHandler` - Real-time display system

## Dependencies & Integration

**External Systems:**
- **AkiraMC Framework**: Core server infrastructure (`shared-api`, `bukkit-api`, `bukkit-engine`)
- **Citizens NPC**: NPC management for advanced game features
- **LunarClient Apollo**: Enhanced client-side features
- **MongoDB**: Configuration and statistics storage
- **HostMC**: Server hosting platform integration

**Target Environment:**
- Minecraft 1.8.8 (Spigot/Paper)
- Legacy version support with modern Java 23 development

## Key Development Notes

**Module Development:**
- Extend `Module` class for new game modes
- Use `ModuleEvent` for custom game mechanics
- Implement roles via `Role` class with powers and effects

**Scenario Development:**
- Extend `Scenario` class for game modifiers
- Register event listeners for scenario-specific behavior
- Use configuration classes for customizable parameters

**Power Development:**
- Extend appropriate power base class (`RightClickPower`, `ItemPower`, etc.)
- Implement cooldown and restriction logic
- Use pre-use and post-use events for complex interactions

**Configuration:**
- Use custom type adapters for complex serialization
- Implement menu classes for in-game configuration editing
- MongoDB integration for persistent storage

**Testing:**
- Requires AkiraMC test server environment
- Engine module produces the deployable plugin JAR
- API module should remain interface-only