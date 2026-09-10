package com.github.ThomSipkens

import com.github.ThomSipkens.Util.ENDCOLOR
import com.github.ThomSipkens.Util.RED
import com.github.ThomSipkens.emulator.EmulatorComponent
import kotlinx.serialization.json.Json
import java.io.File

fun main(args: Array<String>) {
    require(args.isNotEmpty()) {
        throw Exception("$RED[Engine] - Error - Could not start the engine. A file path is required as an argument.")
    }
    val filePath : String = args[0]
    val emulator : EmulatorComponent = readEmulator(args[0])
}

private fun readEmulator(filePath : String) : EmulatorComponent {
    val customJson = Json {
        classDiscriminator = "JsonDiscriminatorType"
        ignoreUnknownKeys = true
    }

    val file : File = File(filePath)

    if (file.exists() && file.canRead()) {
        return customJson.decodeFromString<EmulatorComponent>(file.readText())
    }

    throw Exception("$RED[Deserialization] - Error - Could not load emulator file $filePath. Check if the file exists and that there is permission to access it.$ENDCOLOR")
}