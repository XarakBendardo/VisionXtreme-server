from ultralytics import YOLOWorld, YOLO
import os


def main() -> None:
    model = YOLOWorld("yolov8s-worldv2.pt")
    model.set_classes(["dummy"])
    model.save("/etc/vision-xtreme/storage/models/vl.pt")
    os.remove("yolov8s-worldv2.pt")

    model = YOLO("yolov8s.pt")
    model.save("/etc/vision-xtreme/storage/models/detection_base.pt")
    os.remove("yolov8s.pt")

if __name__ == "__main__":
    main()