package com.cgvsu.render_engine;

import com.cgvsu.math.Vector3f;
import com.cgvsu.math.Matrix4f;

public class Camera {
    public Camera(
            final Vector3f position,
            final Vector3f target,
            final float fov,
            final float aspectRatio,
            final float nearPlane,
            final float farPlane) {
        this.position = position;
        this.target = target;
        this.fov = fov;
        this.aspectRatio = aspectRatio;
        this.nearPlane = nearPlane;
        this.farPlane = farPlane;
    }

    public void setPosition(final Vector3f position) {
        this.position = position;
    }

    public void setTarget(final Vector3f target) {
        this.target = target;
    }

    public void setAspectRatio(final float aspectRatio) {
        this.aspectRatio = aspectRatio;
    }

    public Vector3f getPosition() {
        return position;
    }

    public Vector3f getTarget() {
        return target;
    }

    public void movePosition(final Vector3f translation) {
        Vector3f next = position.add(translation);
        if (next.x != target.x || next.z != target.z) {
            position = next;
        }
    }

    public void moveTarget(final Vector3f translation) {
        this.target = this.target.add(translation);
    }

    public void rotate(double dx, double dy) {
        Vector3f offset = position.subtract(target);
        double radius = offset.length();
        double yaw = Math.atan2(offset.x, offset.z) + dx * 0.005;
        double pitch = Math.atan2(offset.y, Math.hypot(offset.x, offset.z)) + dy * 0.005;
        double limit = Math.toRadians(89);
        pitch = Math.max(-limit, Math.min(limit, pitch));
        double horizontal = radius * Math.cos(pitch);
        position = target.add(new Vector3f(
                (float) (horizontal * Math.sin(yaw)),
                (float) (radius * Math.sin(pitch)),
                (float) (horizontal * Math.cos(yaw))
        ));
    }

    public void pan(double dx, double dy, double height) {
        if (height <= 0) {
            return;
        }
        Vector3f direction = target.subtract(position);
        Vector3f right = new Vector3f(0, 1, 0).cross(direction).normalize();
        Vector3f up = direction.cross(right).normalize();
        double factor = direction.length() * Math.tan(fov / 2) / height;
        Vector3f shift = right.multiply((float) (-dx * factor))
                .add(up.multiply((float) (dy * factor)));
        position = position.add(shift);
        target = target.add(shift);
    }

    public void zoom(double delta) {
        Vector3f offset = position.subtract(target);
        double distance = offset.length() * Math.exp(-delta * 0.003);
        distance = Math.max(nearPlane * 2, Math.min(10000, distance));
        position = target.add(offset.normalize().multiply((float) distance));
    }

    Matrix4f getViewMatrix() {
        return GraphicConveyor.lookAt(position, target);
    }

    Matrix4f getProjectionMatrix() {
        return GraphicConveyor.perspective(fov, aspectRatio, nearPlane, farPlane);
    }
    private Vector3f position;
    private Vector3f target;
    private float fov;
    private float aspectRatio;
    private float nearPlane;
    private float farPlane;
}