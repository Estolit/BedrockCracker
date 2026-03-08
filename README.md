# BedrockCracker
___
Tool for manipulating world level RNG in order to force End Pillar generation position, helping with Bedrock item obtention in Minecraft.  
Version range: 1.5-1.8

```mermaid
---
    title: "How to use"
---
flowchart TB
    
    subgraph step1 [Step 1: Installation]
        direction LR
        download["Download the program from the <a href='https://github.com/Estolit/BedrockCracker/releases'>releases</a>"]
        clone["Clone the <a href='https://github.com/Estolit/BedrockCracker'>repository</a> from GitHub"]
        --> buildProgram["`Build the program`"]
        buildProgram & download
        -->
        install["`install java 21`"]
    end
    
    subgraph step2 [Step 2: Usage]
        direction LR
        subgraph preBuild[Preparation]
            watch["watch the <a href='https://www.youtube.com/watch?v=dQw4w9WgXcQ' target='_blank'>tutorial video</a>"] 
            -.->
            choice{"`Choose Design`"}
            
            preset["`Use preset design`"]
            custom["`Create custom design`"]
            
            choice -->|Preset| preset
            choice -->|Custom| custom
            
            custom --> upload["`Upload .nbt schematic file`"]
            preset --> get["`Get the preset world download`"]
            upload --> get
            
        end
        subgraph build[Build your setup]
            building["`build your setup in Minecraft using the provided files`"]
            
        end
        subgraph crack
            run2["`run the \<*cracker?*\> program with your settings`"]
            -->
            getOutput["`read output from hoppers`"]
            -->
            crack&run["`run the cracker and get the advances`"]
            -->
            advance["`advance the number of calls outputed`"]
            -->
            finish["`go pick up bedrock`"]
        end
        preBuild --> build --> crack
    end

    
    step1 --> step2
```
