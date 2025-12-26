# BedrockCracker
___
Tool for manipulating world level RNG in order to force End Pillar generation position, helping with Bedrock item obtention in Minecraft.  
Version range: 1.5-1.8

``` mermaid
---
title: Bedrock Cracker
---

flowchart LR

subgraph App.java
    main
end

subgraph GUI.java
    main ==>show
    show --> createInfoPanel
    show --> createVersionPanel
    show --> createSetupPanel
    show --> createCrackerPanel
    
    subgraph Events
        versionSelect
        runButton
        crackButton
        clearButton
    end
    
end

subgraph Cracker.java
    crackButton --> crackSeed
    runButton --> run
end

subgraph Simulation.java
    run --> simulate
    simulate --> findAdvances
end

createVersionPanel --> versionSelect
createCrackerPanel --> runButton
createCrackerPanel --> crackButton
createCrackerPanel & createSetupPanel --> clearButton
simulate o--o|current seed| crackSeed

```
