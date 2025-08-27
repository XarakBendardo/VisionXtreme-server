from ultralytics import YOLO
from sys import argv


def main() -> None:
    _, model_path, project_directory, epochs_count = argv
    epochs_count = int(epochs_count)

    data_path = f"{project_directory}/config.yaml"

    model = YOLO(model_path)
    model.train(data=data_path, epochs=epochs_count, project=f"{project_directory}/runs", batch=2, imgsz=320)


if __name__ == "__main__":
    main()