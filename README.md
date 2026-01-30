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
        download["Download the program from the <a href='https://github.com/Estolit/BedrockCracker/releases'>releases</a>"]
        clone["Clone the <a href='https://github.com/Estolit/BedrockCracker'>repository</a> from GitHub"]
        --> 
        buildProgram["`Build the program`"]
        install["`Install java 21`"]
        buildProgram & download --> install
    end
    
    subgraph step2 [Step 2: Usage]
        direction LR
        subgraph preBuild[Preparation]
            watch["Watch the <a href='https://www.youtube.com/watch?v=dQw4w9WgXcQ' target='_blank'>tutorial video</a>"] 
            -.->
            choice{"`Choose Design`"}
            
            preset["`Use preset design`"]
            custom["`Create custom design`"]
            
            choice -->|Preset| preset
            choice -->|Custom| custom
            
            custom --> upload["Upload 15<sup>2</sup> chunk .schematic file"]
            preset --> get["`Get the preset download`"]
            
        end
        subgraph build[Build your setup]
            building["`Build your setup in Minecraft`"]
            
        end
        subgraph crack
            run2["`Run the program with your settings`"]
            -->
            getOutput["`Read output from hoppers`"]
            -->
            crack&run["`Run the cracker and get the advances`"]
            -->
            advance["`Advance the number of calls outputed`"]
            -->
            finish["`Go pick up bedrock`"]
        end
        preBuild --> build --> crack
    end

    
    step1 --> step2
```
