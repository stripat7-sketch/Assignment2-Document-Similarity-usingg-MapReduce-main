package com.example;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

public class DocumentSimilarityReducer extends Reducer<Text, Text, Text, Text> {

    @Override
    public void reduce(Text key, Iterable<Text> values, Context context)
            throws IOException, InterruptedException {

        Set<String> documentSet = new HashSet<>();
        for (Text val : values) {
            documentSet.add(val.toString());
        }

        List<String> documents = new ArrayList<>(documentSet);

        for (int i = 0; i < documents.size(); i++) {
            for (int j = i + 1; j < documents.size(); j++) {
                String doc1 = documents.get(i);
                String doc2 = documents.get(j);

                String pair;
                if (doc1.compareTo(doc2) < 0) {
                    pair = doc1 + "," + doc2;
                } else {
                    pair = doc2 + "," + doc1;
                }

                context.write(new Text(pair), new Text("1"));
            }
        }
    }
}