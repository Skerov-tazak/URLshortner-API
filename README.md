# How to run API on your local machine:
All steps were tested on Ubuntu 23.10 "Mantic".

## 1. Set up PostgreSQL:

- If you don't have PostgreSQL installed, you can install it by running:
```
sudo apt install postgresql
```

or on Windows download PostgreSQL from [website](https://www.postgresql.org/download/windows/) (it should be accessible
via terminal by default).

- Next, access the default DB called 'template' by using:
 ```
sudo -u postgres psql template1
```
or on Windows use
```
psql template1 postgres
```
where Postgres is username provided on installation. Then log in via password provided on installation. 
- Now, create a new user and a new database:
```
CREATE USER xyz WITH PASSWORD 'ccc'; // Create a user with name xyz and password ccc
CREATE DATABASE abc WITH OWNER xyz; // Create a DB with name abc with owner xyz 
```

- After that, you may need to restart the database:
```
sudo systemctl restart postgresql.service
```

## 2. Connect the newly created DB with the Spring:
- First of all, create a copy of the 'application.properties.example' file, but without the '.example' part.
- Now, you need to update these three fields inside the application.properties file:
```
spring.datasource.url=jdbc:postgresql://localhost:5432/abc // 'abc' is the name of the DB.
spring.datasource.username=xyz // 'xyz' is the name of the owner.
spring.datasource.password=ccc // ccc is the password for the owner.
```

## 3. Start the API:
You can start the API in two ways:
1. Using the terminal:
```
./mvnw.sh spring-boot:run
```
or on Windows using:
```
mvnw.cmd spring-boot:run
```

2. Using an IDE (e.g., IntelliJ):
- Navigate to the `UrlsApplication` file located at `src/main/java/io/urls/`.
- Run the file using the IDE's execution functionality.

## 4. Set up docker for tests (optional):
- First, you have to set up the docker repository by running:
```
# Add Docker's official GPG key:
sudo apt-get update
sudo apt-get install ca-certificates curl
sudo install -m 0755 -d /etc/apt/keyrings
sudo curl -fsSL https://download.docker.com/linux/ubuntu/gpg -o /etc/apt/keyrings/docker.asc
sudo chmod a+r /etc/apt/keyrings/docker.asc

# Add the repository to Apt sources:
echo \
  "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.asc] https://download.docker.com/linux/ubuntu \
  $(. /etc/os-release && echo "$VERSION_CODENAME") stable" | \
  sudo tee /etc/apt/sources.list.d/docker.list > /dev/null
sudo apt-get update
```

- Now, install the docker itself:
```
sudo apt-get install docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin
```

- You can check if the installation works properly by running:
```
sudo docker run hello-world
```
You can find more information about the process here:
https://docs.docker.com/engine/install/ubuntu/.

Now you should be able to run tests by using:
```
./mvnw.sh test
```
Or alternatively, you can use your IDE (e.g. Intellij IDEA) and use its functionality to run tests. \
During this process, you may encounter an issue that your program can't find any appropriate docker.
One possible solution (which works on Ubuntu) is to allow Docker to run without requiring sudo permissions.
```
// Basically, these commands gives a docker the root-permission to create test conatainers.
sudo groupadd docker
sudo gpasswd -a $USER docker
sudo service docker restart
```
You can find more information about possible fixes here:\
https://stackoverflow.com/questions/61108655/test-container-test-cases-are-failing-due-to-could-not-find-a-valid-docker-envi.

## 5. Generating Jooq code:

- Navigate to 'application.properties' and set:
```
jooq.codegen.skip=false
```

- Use command (In IntelliJ open Maven tool window and find it under 'Execute Maven Goal'):
```
mvn spring-boot:run
```
- Change 'jooq.codegen.skip' back to 'true':
```
jooq.codegen.skip=true
```

## 6. API requests:

- For this part you will need to be connected to the university network. 
One way to do it is to be in the university building connected to university network, ie. eduroam.
Another way to do it is to use a VPN.
You can find instructions on how to do it here: https://it.uw.edu.pl/pl/uslugi/UslugiInternetVPN/.
- Run the frontend JavaScript Angular Server (urls repo). Go to http://localhost:4200/ and log in. You should be given a user token. Copy it.
- Run the backend Java Spring API (urls-api repo).
- Most of the API requests need to contain an Authorization header which is of the form "Bearer &lt;token&gt;". For example:
```
curl -X 'GET' \
  'http://localhost:5000/greeting?name=World' \
  -H 'accept: */*' \
  -H 'Authorization: Bearer eyJhbGci(...)
```
- You can also go to http://localhost:5000/swagger-ui/index.html and use the graphical user interface that helps running api requests; put the "Bearer &lt;token&gt;" first into the Value field in the pop-up under the green Authorize button (just in case: do not enter the quotation marks).

# How to run API in a docker container
## 1. Set Up Docker
See the setup for Ubuntu described above.
After successfully installing Docker, install `docker-compose` with the following command:
```
sudo apt install docker-compose
```

## 2. Download Docker Maven Image
Download the Docker Maven image:
```
sudo docker pull maven
```

## 3. Run the Container
To build your image for the first time, run:
```
sudo docker-compose up --build
```
This command builds and runs the container. The `--build` flag is required only
for the first build or when you make changes to the `Dockerfile` or
`docker-compose.yml`.

After the initial build, you can start the container with:

```
sudo docker-compose up
```
And stop it using:
```
sudo docker-compose down
```
or `Ctrl+C` in the terminal where it's running.

When the container is up, you can go to [http://localhost:5000/](http://localhost:5000/) to check if
the API is working correctly.
