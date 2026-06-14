"""PyMongo 索引和 hint 示例。hint 是查询提示，不是 create_index 的常规参数。"""

from pymongo import ASCENDING, DESCENDING, MongoClient

URI = "mongodb://localhost:27017"
DB_NAME = "student_demo"


def main() -> None:
    with MongoClient(URI) as client:
        students = client[DB_NAME]["students"]
        students.create_index([("major", ASCENDING)], name="idx_students_major_py")
        students.create_index(
            [("className", ASCENDING), ("age", DESCENDING)],
            name="idx_students_class_age_py",
        )
        for index in students.list_indexes():
            print(index)
        for doc in students.find({"major": "大数据技术"}).hint("idx_students_major_py"):
            print(doc)


if __name__ == "__main__":
    main()
