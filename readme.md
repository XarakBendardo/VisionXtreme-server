# VisionXtreme server

## Authors
Marcin Wawrzyniak, Faculty of Electronics and Information Technology WUT

## About the project

### Overview
VisionXtreme is a system that aims to help in annotating image sets for object detection.
The project was implemented as a main part of bachelor thesis titled
_The application of vision-language models to support the image
annotation process_.

The project uses 2 machine learning models designed by [Ultralytics](https://www.ultralytics.com/):
- [YOLOv8Worldv2](https://docs.ultralytics.com/models/yolo-world/):  a vision language model designed for open
vocabulary object detection. In the project it is used for preannotation.
- [YOLOv8](https://docs.ultralytics.com/models/yolov8/): an object detection model. In the project it is used as a 
target detection model that users can train on annotated image set.

This project contains the code of VisionXtreme system server. The client application can be accessed [here](https://github.com/XarakBendardo/VisionXtreme-client).

### Features
In current version the system provides the following features:
- Registration and login using Google account.
- Creating projects and uploading image sets. Image set should be uploaded as a single directory 
(which can have subdirectories). Supported image types are JPEG and PNG.
- Running preannotation.
- Modification of automatically generated annaotations.
- Fully manual annotation.
- Downloading the annotations in YOLO format.
- Training the detection model and getting overview of the results.
- Downloading the results along with the trained model.

## Project structure
The server has a standard three-tier architecture implemented in Springboot.

### Packages
- `config` package contains implementations of Springboot configuration classes.
- `controller` package contains Spring rest controllers defining entry points of the server.
- `dto` package contains DTO classes and has following subpackages:
  - `domain` package contains DTOs required by the business logic of the system.
  - `network` package contains utility DTOs used in network communication, e.g.
  definitions of HTTP request and response bodies.
- `exception` package contains custom exception classes and a global exception handler.
- `repository` package contains DAOs.
  - `iface` package contains interfaces of the DAOs.
  - `impl` package contains their implementations.
- `runner` package contains runner classes responsible for running and other interaction with the models.
  Analogically to `repository` package it is divided into packages:
  - `iface`.
  - `impl`.
- `security` package contains classes responsible for security, such as authentication and authorization classes,
JWT validation etc.
- `service` package contains service classes responsible for performing business logic.
- `util` package contains utility classes used by specific implementations of interfaces.
- `validator` package contains data validators responsible for checking validity of data sent to the server.
Analogically to `repository` package it is divided into subpackages:
  - `iface`.
  - `impl`.

### Tests
There are the following types of tests implemented in the project:
- **Unit tests** implemented in `unit` test package. The structure of `unit` subpackages is analogical
to the structure described in section above.
- **Integration tests** are implemented in `integration` test package. The structure of subpackages is based
on the subject of testing.

The tests should be run using Maven with `mvn test` command.

### Resources
The content of `src/main/resources` directory is as follows:
- `application.properties` file contains configuration data for the application and Spring framework.
- `scripts` directory contains small scripts written in Python:
  - `download_models.py` used during docker image building for downloading the pretrained models.
  - `run_detection_model.py` used by business logic classes to launch detection model training.
  - `run_vl_model.py` used by business logic classes to run preannotation.

## Launching the server

### Prerequisites
1. Docker installed.
2. Maven 3.8.8.
3. JDK 17.

### Setting up .env
1. Configure a Google client ID following [this instruction](https://support.google.com/cloud/answer/15549257?sjid=5233424594160242619-EU).
Remember **client app secret** and **client app ID**.
2. Generate an app JWT secret. Any tool can be used. The secret used during development was generated using openssl.
3. In `.env` file set 
   - `APP_JWT_SECRET` to the secrete generated in step 2.
   - `GOOGLE_CLIENT_SECRET` to the Google client app secret saved in step 1.

### Setting up application.properties
1. Set `app.client.url` to the URL of the client application.
2. Set `spring.security.oauth2.client.registration.google.client-id` to the id saved in step 1 of **Setting up .env** section.

### Building and starting the server
To build and run the server use commands provided in section **Useful commands**.

## Useful commands
1. The commands shown below should be run **in project root directory**.
2. The names inside `<>` can be chosen freely.

### Building the container:
- running tests before the build:
```shell
mvn clean package; docker build -t <image-name> .
```

- skipping tests:
```shell
mvn clean package -DskipTests; docker build -t <image-name> .
```

### Running the container
```shell
docker run --name vision-xtreme-server -p 8080:8080 --env-file .env <container-name>
```

**Attention!** The command will not work unless `.env` has proper values set.

### Stopping the container
```shell
docker stop <container-name>
```

### Starting stopped container
```shell
docker start <container-name>
```

### Rebuild and start
When fully recreating the image and container it is recommended to use command below:
```shell
docker stop <container-name>; docker rm <image-name> ; mvn clean package -DskipTests; docker build -t <image-name> . ; docker run --name <container-name> -p 8080:8080 --env-file .env <image-name>
```

Example with both `<image-name>` and `<container-name>` set to `vision-xtreme-server`:
```shell
docker stop vision-xtreme-server; docker rm vision-xtreme-server ; mvn clean package -DskipTests; docker build -t vision-xtreme-server . ; docker run --name vision-xtreme-server -p 8080:8080 --env-file .env vision-xtreme-server
```
