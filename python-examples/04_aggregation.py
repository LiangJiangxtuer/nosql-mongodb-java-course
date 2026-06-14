"""PyMongo 聚合示例，对照 Java 的 ScoreReportService。"""

from pymongo import MongoClient

URI = "mongodb://localhost:27017"
DB_NAME = "student_demo"


def main() -> None:
    pipeline = [
        {"$match": {"examBatch": "2026期末"}},
        {
            "$group": {
                "_id": "$courseId",
                "count": {"$sum": 1},
                "avgScore": {"$avg": "$score"},
                "maxScore": {"$max": "$score"},
                "minScore": {"$min": "$score"},
            }
        },
        {"$sort": {"avgScore": -1}},
    ]
    with MongoClient(URI) as client:
        for doc in client[DB_NAME]["scores"].aggregate(pipeline):
            print(doc)


if __name__ == "__main__":
    main()
