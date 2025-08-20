package com.example.visionextreme.dto.domain;

public record AnnotationYoloFormat(int classIdx, double xCenter, double yCenter, double width, double height) {
    @Override
    public String toString() {
        return String.format("%d %f %f %f %f", this.classIdx, this.xCenter, this.yCenter, this.width, this.height);
    }
}
