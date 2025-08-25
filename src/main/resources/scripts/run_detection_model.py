from ultralytics import YOLO
from sys import argv


def main() -> None:
    _, model_path, data_path, epochs_count = argv
    epochs_count = int(epochs_count)

    model = YOLO(model_path)
    model.train(data=data_path, epochs=epochs_count)


if __name__ == "__main__":
    main()