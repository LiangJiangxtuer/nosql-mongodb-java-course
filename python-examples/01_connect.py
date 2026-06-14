"""PyMongo 连接示例，对照 Java 的 MongoClients.create(uri)。"""

from pymongo import MongoClient

URI = "mongodb://localhost:27017"


def main() -> None:
    with MongoClient(URI, serverSelectionTimeoutMS=2000) as client:
        client.admin.command("ping")
        print("MongoDB 连接成功")
        print(client.list_database_names())


if __name__ == "__main__":
    main()
