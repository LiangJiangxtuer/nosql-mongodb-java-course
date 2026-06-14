"""PyMongo CRUD 示例，对照 Java 的 StudentDao。"""

from pymongo import MongoClient

URI = "mongodb://localhost:27017"
DB_NAME = "student_demo"


def main() -> None:
    with MongoClient(URI) as client:
        students = client[DB_NAME]["students"]
        students.update_one(
            {"_id": "PY001"},
            {
                "$set": {
                    "name": "Python学生",
                    "age": 20,
                    "major": "大数据技术",
                    "className": "大数据2301",
                    "contact": {"phone": "13300000000", "city": "长沙"},
                },
                "$addToSet": {"tags": "PyMongo"},
            },
            upsert=True,
        )
        print(students.find_one({"_id": "PY001"}))
        students.update_one({"_id": "PY001"}, {"$inc": {"points": 10}})
        students.delete_one({"_id": "PY_TEMP"})


if __name__ == "__main__":
    main()
