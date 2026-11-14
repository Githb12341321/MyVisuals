package com.myvisuals.waypoint;

import java.util.Objects;

public class Waypoint {

    private String name;
    private double x;
    private double y;
    private double z;
    private String dimension;
    private int color;

    public Waypoint() {
    }

    public Waypoint(String name, double x, double y, double z, String dimension, int color) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.z = z;
        this.dimension = dimension;
        this.color = color;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getZ() {
        return z;
    }

    public void setZ(double z) {
        this.z = z;
    }

    public String getDimension() {
        return dimension;
    }

    public void setDimension(String dimension) {
        this.dimension = dimension;
    }

    public int getColor() {
        return color;
    }

    public void setColor(int color) {
        this.color = color;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Waypoint waypoint = (Waypoint) o;
        return Double.compare(waypoint.x, x) == 0 &&
                Double.compare(waypoint.y, y) == 0 &&
                Double.compare(waypoint.z, z) == 0 &&
                Objects.equals(name, waypoint.name) &&
                Objects.equals(dimension, waypoint.dimension);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, x, y, z, dimension);
    }
}
