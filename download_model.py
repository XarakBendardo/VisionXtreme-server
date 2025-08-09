from ultralytics import YOLOWorld
import os


def main() -> None:
    model = YOLOWorld("yolov8s-worldv2.pt")
    model.set_classes(["dummy"])
    model.save("/etc/vision-xtreme/storage/models/vl.pt")
    os.remove("yolov8s-worldv2.pt")

if __name__ == "__main__":
    main()