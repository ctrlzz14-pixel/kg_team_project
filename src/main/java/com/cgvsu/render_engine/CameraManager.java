package com.cgvsu.render_engine;

import com.cgvsu.math.Vector3f;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CameraManager {
    private final List<Camera> cameras = new ArrayList<>();
    private int activeIndex = 0;

    public CameraManager(Camera initialCamera) {
        cameras.add(initialCamera);
    }

    public Camera getActiveCamera() {
        return cameras.get(activeIndex);
    }

    public int getActiveIndex() {
        return activeIndex;
    }

    public int getCameraCount() {
        return cameras.size();
    }

    public List<Camera> getCameras() {
        return Collections.unmodifiableList(cameras);
    }

    public Camera addCamera() {
        Camera current = getActiveCamera();
        Vector3f newPos = current.getPosition().add(new Vector3f(20, 15, 20));
        Camera newCam = new Camera(
                newPos,
                new Vector3f(0, 0, 0),
                1.0F, 1, 0.01F, 10000
        );
        cameras.add(newCam);
        activeIndex = cameras.size() - 1;
        return newCam;
    }

    public boolean removeActiveCamera() {
        if (cameras.size() <= 1) {
            return false;
        }
        cameras.remove(activeIndex);
        if (activeIndex >= cameras.size()) {
            activeIndex = cameras.size() - 1;
        }
        return true;
    }

    public void nextCamera() {
        if (!cameras.isEmpty()) {
            activeIndex = (activeIndex + 1) % cameras.size();
        }
    }

    public void selectCamera(int index) {
        if (index >= 0 && index < cameras.size()) {
            activeIndex = index;
        }
    }
}
