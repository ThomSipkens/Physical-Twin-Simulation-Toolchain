package com.github.ThomSipkens.protocols.opcua

import com.github.ThomSipkens.protocols.OPCUAComponent
import com.github.ThomSipkens.util.DSLTag
import com.github.ThomSipkens.util.ENDCOLOR
import com.github.ThomSipkens.util.ORANGE

/*
    Created by T.K.H. Sipkens (1372475)
    Eindhoven University of Technology
    December 2026
 */

@DSLTag
sealed interface OPCUAProtocol {
    fun local(appendix: String = "", port: Int = 4840)
    fun custom(customUrl: String)
    fun input(nodeId: String)
    fun output(nodeId: String)
}

// Build an OPC-UA client component
internal class OPCUABuilder(val name: String) : OPCUAProtocol {
    private var url: String = "opc.tcp://localhost:4840"
    private var inputNode: String = "ns=2;s=inputUpdate"
    private var outputNode: String = "ns=2;s=outputUpdate"

    // Usa a local url
    override fun local(appendix: String, port: Int) {
        val trimmedAppendix = appendix.trimStart('/')
        if (trimmedAppendix.isEmpty()) {
            url = "opc.tcp://localhost:$port"
        } else {
            url = "opc.tcp://localhost:$port/$trimmedAppendix"
        }
    }

    // Use a custom url
    override fun custom(customUrl: String) {
        if (customUrl.startsWith("opc.tcp://")) {
            url = customUrl
        } else {
            println("$ORANGE [OPC-UA] - Warning - '$customUrl' does not start with 'opc.tcp://'. Using default url (opc.tcp://localhost:4840).$ENDCOLOR")
            url = "opc.tcp://localhost:4840"
        }
    }

    // Set the input node
    override fun input(nodeId: String) {
        if (nodeId.isEmpty()) {
            println("$ORANGE [OPC-UA] - Warning - inputNode is empty - Using default value (ns=2;s=inputUpdate).$ENDCOLOR")
            inputNode = "ns=2;s=inputUpdate"
        } else {
            inputNode = nodeId
        }
    }

    // Set the output node
    override fun output(nodeId: String) {
        if (nodeId.isEmpty()) {
            println("$ORANGE [OPC-UA] - Warning - outputNode is empty - Using default value (ns=2;s=outputUpdate).$ENDCOLOR")
            outputNode = "ns=2;s=outputUpdate"
        } else {
            outputNode = nodeId
        }
    }

    fun build(): OPCUAComponent = OPCUAComponent(name, url, inputNode, outputNode)
}