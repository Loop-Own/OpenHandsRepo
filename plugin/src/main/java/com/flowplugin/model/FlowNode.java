package com.flowplugin.model;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents a node in a flow diagram.
 */
public class FlowNode {
    private String id;
    private int x;
    private int y;
    private int width;
    private int height;
    private String desc;
    private String type;
    private String beanId;
    private Map<String, String> data;

    public FlowNode() {
        this.data = new HashMap<>();
    }

    public FlowNode(String id, int x, int y, int width, int height, String desc, String type) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.desc = desc;
        this.type = type;
        this.beanId = null;
        this.data = new HashMap<>();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getBeanId() {
        return beanId;
    }

    public void setBeanId(String beanId) {
        this.beanId = beanId;
    }

    public Map<String, String> getData() {
        return data;
    }

    public void setData(Map<String, String> data) {
        this.data = data;
    }

    public void addData(String key, String value) {
        this.data.put(key, value);
    }

    public String getDataValue(String key) {
        return this.data.get(key);
    }

    /**
     * Get center X position of the node.
     */
    public int getCenterX() {
        return x + width / 2;
    }

    /**
     * Get center Y position of the node.
     */
    public int getCenterY() {
        return y + height / 2;
    }

    /**
     * Get right edge X position of the node.
     */
    public int getRightX() {
        return x + width;
    }

    /**
     * Get bottom edge Y position of the node.
     */
    public int getBottomY() {
        return y + height;
    }

    @Override
    public String toString() {
        return "FlowNode{" +
                "id='" + id + '\'' +
                ", x=" + x +
                ", y=" + y +
                ", width=" + width +
                ", height=" + height +
                ", desc='" + desc + '\'' +
                ", type='" + type + '\'' +
                '}';
    }
}