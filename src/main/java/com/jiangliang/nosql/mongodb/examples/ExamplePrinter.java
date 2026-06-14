package com.jiangliang.nosql.mongodb.examples;

import com.mongodb.MongoClientSettings;
import org.bson.BsonDocument;
import org.bson.conversions.Bson;

public final class ExamplePrinter {

    private ExamplePrinter() {
    }

    public static void printBson(String title, Bson bson) {
        BsonDocument document = bson.toBsonDocument(BsonDocument.class, MongoClientSettings.getDefaultCodecRegistry());
        System.out.println("== " + title + " ==");
        System.out.println(document.toJson());
    }
}
