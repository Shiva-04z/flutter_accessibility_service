package com.example.flutter_accessibility_service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import io.flutter.plugin.common.EventChannel

class CustomAccessibilityService : AccessibilityService() {

    companion object {
        var eventSink: EventChannel.EventSink? = null
        private var lastScreenText: String = ""
        private var instance: CustomAccessibilityService? = null

        fun getInstance(): CustomAccessibilityService? = instance

        fun getLastScreenText(): String = lastScreenText

        fun performGlobalAction(action: Int): Boolean {
            return instance?.performGlobalAction(action) ?: false
        }

        fun getAccessibilityNodeInfo(): List<Map<String, Any>> {
            val rootNode = instance?.rootInActiveWindow
            return if (rootNode != null) {
                parseAccessibilityNodeInfo(rootNode)
            } else {
                emptyList()
            }
        }

        private fun parseAccessibilityNodeInfo(node: AccessibilityNodeInfo): List<Map<String, Any>> {
            val result = mutableListOf<Map<String, Any>>()
            parseNode(node, result)
            return result
        }

        private fun parseNode(node: AccessibilityNodeInfo, result: MutableList<Map<String, Any>>) {
            val nodeInfo = mutableMapOf<String, Any>()

            node.text?.let {
                nodeInfo["text"] = it.toString()
            }

            node.contentDescription?.let {
                nodeInfo["contentDescription"] = it.toString()
            }

            nodeInfo["className"] = node.className?.toString() ?: ""
            nodeInfo["packageName"] = node.packageName?.toString() ?: ""
            nodeInfo["viewIdResourceName"] = node.viewIdResourceName ?: ""
            nodeInfo["isClickable"] = node.isClickable
            nodeInfo["isFocusable"] = node.isFocusable
            nodeInfo["isEnabled"] = node.isEnabled
            nodeInfo["isChecked"] = node.isChecked
            nodeInfo["isSelected"] = node.isSelected

            result.add(nodeInfo)

            for (i in 0 until node.childCount) {
                node.getChild(i)?.let {
                    parseNode(it, result)
                }
            }
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val rootNode = rootInActiveWindow
        if (rootNode != null) {
            lastScreenText = getTextFromNode(rootNode)
            eventSink?.success(lastScreenText)
        }
    }

    private fun getTextFromNode(node: AccessibilityNodeInfo?): String {
        if (node == null) return ""
        val sb = StringBuilder()

        node.text?.let {
            if (it.isNotEmpty()) {
                sb.append(it).append(" ")
            }
        }

        if (node.contentDescription != null) {
            sb.append(node.contentDescription).append(" ")
        }

        for (i in 0 until node.childCount) {
            sb.append(getTextFromNode(node.getChild(i)))
        }

        return sb.toString().trim()
    }

    override fun onInterrupt() {
        // Handle interruption
    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null
    }
}