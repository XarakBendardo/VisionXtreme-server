import os
import shutil
from sys import argv
from ultralytics import YOLO

def main() -> None:
    _, model_path, project_directory, epochs_count = argv
    epochs_count = int(epochs_count)

    runs_dir = os.path.join(project_directory, "runs")
    if os.path.exists(runs_dir):
        shutil.rmtree(runs_dir)

    data_path = os.path.join(project_directory, "config.yaml")

    model = YOLO(model_path)
    model.train(
        data=data_path,
        epochs=epochs_count,
        project=runs_dir,
        batch=2,
        imgsz=320
    )

if __name__ == "__main__":
    main()
