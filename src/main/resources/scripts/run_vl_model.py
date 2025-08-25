from ultralytics import YOLOWorld
import sys
from pathlib import Path


def get_label_file_path(img_path: str) -> str:
    parts = list(Path(img_path).parts)
    img_dir_idx = parts.index("images")
    parts[img_dir_idx] = "labels"
    parts[-1] = f"{parts[-1].split('.')[0]}.txt"
    return str(Path(*parts))


def truncate_existing(file_path: str) -> None:
    open(file_path, "w").close()


def main() -> None:
    model_path = sys.argv[1]
    dir_path = Path(sys.argv[2])
    classes = sys.argv[3].split(",")

    model = YOLOWorld(model_path)
    model.set_classes(classes)
    img_paths_file = dir_path / "imgNames.txt"
    img_dir = dir_path / "images"

    img_paths = []
    with open(img_paths_file, "r") as f:
        img_paths = [img_dir / line.strip() for line in f]

    results = model.predict(img_paths)

    for r in results:
        label_file_path = get_label_file_path(r.path)
        truncate_existing(label_file_path)
        r.save_txt(label_file_path)


if __name__ == "__main__":
    main()