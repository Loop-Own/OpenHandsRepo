package com.flowplugin.parser;

import com.flowplugin.model.FlowDiagram;
import com.flowplugin.model.FlowLine;
import com.flowplugin.model.FlowNode;
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.JDOMException;
import org.jdom2.input.SAXBuilder;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Parser for .flw XML flow diagram files.
 */
public class FlowXmlParser {
    private SAXBuilder builder;

    public FlowXmlParser() {
        this.builder = new SAXBuilder();
    }

    /**
     * Parse an InputStream containing XML data.
     */
    public FlowDiagram parse(InputStream input) throws IOException, JDOMException {
        Document doc = builder.build(input);
        Element root = doc.getRootElement();
        
        return parseDiagramElement(root);
    }

    /**
     * Parse XML content from a String.
     */
    public FlowDiagram parse(String xmlContent) throws IOException, JDOMException {
        Document doc = builder.build(new java.io.StringReader(xmlContent));
        Element root = doc.getRootElement();
        
        return parseDiagramElement(root);
    }

    private FlowDiagram parseDiagramElement(Element root) {
        String version = root.getAttributeValue("version");
        String diagramId = root.getAttributeValue("id");
        
        if (version == null) {
            version = "1.0";
        }

        FlowDiagram diagram = new FlowDiagram(version);

        // Parse nodes
        Element nodesElement = root.getChild("nodes");
        if (nodesElement != null) {
            List<Element> nodeElements = nodesElement.getChildren("node");
            for (Element nodeElement : nodeElements) {
                FlowNode node = parseNodeElement(nodeElement);
                if (node != null) {
                    diagram.addNode(node);
                }
            }
        }

        // Parse lines
        Element linesElement = root.getChild("lines");
        if (linesElement != null) {
            List<Element> lineElements = linesElement.getChildren("line");
            for (Element lineElement : lineElements) {
                FlowLine line = parseLineElement(lineElement);
                line = parseLineElement(lineElement);
                if (line != null) {
                    diagram.addLine(line);
                }
            }
        }

        return diagram;
    }

    private FlowNode parseNodeElement(Element element) {
        String id = element.getAttributeValue("id");
        if (id == null || id.isEmpty()) {
            return null;
        }

        int xPos = parseInt(element.getAttributeValue("xPos"), 0);
        int yPos = parseInt(element.getAttributeValue("yPos"), 0);
        int width = parseInt(element.getAttributeValue("Width"), 100);
        int height = parseInt(element.getAttributeValue("Height"), 40);

        String desc = getChildText(element, "desc");
        String type = getChildText(element, "type");
        String beanId = getChildText(element, "beanId");

        FlowNode node = new FlowNode(id, xPos, yPos, width, height, desc, type);
        node.setBeanId(beanId);

        // Parse data-map
        Element dataMapElement = element.getChild("data-map");
        if (dataMapElement != null) {
            Map<String, String> data = new HashMap<>();
            List<Element> dataElements = dataMapElement.getChildren("data");
            for (Element dataElement : dataElements) {
                String key = dataElement.getAttributeValue("key");
                String expr = dataElement.getAttributeValue("expr");
                String dataDesc = dataElement.getAttributeValue("desc");
                if (key != null) {
                    if (expr != null) {
                        data.put(key + "_expr", expr);
                    }
                    if (dataDesc != null) {
                        data.put(key + "_desc", dataDesc);
                    }
                }
            }
            node.setData(data);
        }

        return node;
    }

    private FlowLine parseLineElement(Element element) {
        String from = element.getAttributeValue("from");
        String to = element.getAttributeValue("to");
        
        if (from == null || from.isEmpty() || to == null || to.isEmpty()) {
            return null;
        }

        String condition = element.getAttributeValue("condition");
        String desc = element.getAttributeValue("desc");

        FlowLine line = new FlowLine(from, to, condition, desc);
        
        // Also support element-based description
        if (desc == null || desc.isEmpty()) {
            desc = element.getTextNormalize();
        }
        if (desc != null && !desc.isEmpty()) {
            line.setDesc(desc);
        }

        return line;
    }

    private String getChildText(Element parent, String childName) {
        Element child = parent.getChild(childName);
        if (child != null) {
            String text = child.getTextNormalize();
            if (text != null && !text.isEmpty()) {
                return text;
            }
        }
        return null;
    }

    private int parseInt(String value, int defaultValue) {
        if (value == null || value.isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Generate XML from a FlowDiagram.
     */
    public String toXml(FlowDiagram diagram) {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<diagram version=\"1.0\">\n");
        
        // Nodes
        sb.append("\t<nodes>\n");
        for (FlowNode node : diagram.getNodes()) {
            sb.append("\t\t<node id=\"").append(escapeXml(node.getId())).append("\" ");
            sb.append("xPos=\"").append(node.getX()).append("\" ");
            sb.append("yPos=\"").append(node.getY()).append("\" ");
            sb.append("Width=\"").append(node.getWidth()).append("\" ");
            sb.append("Height=\"").append(node.getHeight()).append("\">\n");
            
            if (node.getDesc() != null) {
                sb.append("\t\t\t<desc>").append(escapeXml(node.getDesc())).append("</desc>\n");
            }
            if (node.getType() != null) {
                sb.append("\t\t\t<type>").append(escapeXml(node.getType())).append("</type>\n");
            }
            if (node.getBeanId() != null) {
                sb.append("\t\t\t<beanId>").append(escapeXml(node.getBeanId())).append("</beanId>\n");
            }
            
            // Data map
            if (!node.getData().isEmpty()) {
                sb.append("\t\t\t<data-map>\n");
                Map<String, String> data = node.getData();
                for (Map.Entry<String, String> entry : data.entrySet()) {
                    if (entry.getKey().endsWith("_expr")) {
                        String key = entry.getKey().substring(0, entry.getKey().length() - 5);
                        String desc = data.get(key + "_desc");
                        String expr = entry.getValue();
                        
                        sb.append("\t\t\t\t<data key=\"").append(escapeXml(key)).append("\" ");
                        sb.append("expr=\"").append(escapeXml(expr)).append("\"");
                        if (desc != null) {
                            sb.append(" desc=\"").append(escapeXml(desc)).append("\"");
                        }
                        sb.append("/>\n");
                    }
                }
                sb.append("\t\t\t</data-map>\n");
            }
            
            sb.append("\t\t</node>\n");
        }
        sb.append("\t</nodes>\n");
        
        // Lines
        sb.append("\t<lines>\n");
        for (FlowLine line : diagram.getLines()) {
            sb.append("\t\t<line from=\"").append(escapeXml(line.getFrom())).append("\" ");
            sb.append("to=\"").append(escapeXml(line.getTo())).append("\"");
            
            if (line.getCondition() != null) {
                sb.append(" condition=\"").append(escapeXml(line.getCondition())).append("\"");
            }
            if (line.getDesc() != null) {
                sb.append(" desc=\"").append(escapeXml(line.getDesc())).append("\"");
            }
            sb.append("/>\n");
        }
        sb.append("\t</lines>\n");
        
        sb.append("</diagram>\n");
        
        return sb.toString();
    }

    private String escapeXml(String text) {
        if (text == null) {
            return "";
        }
        return text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;");
    }
}