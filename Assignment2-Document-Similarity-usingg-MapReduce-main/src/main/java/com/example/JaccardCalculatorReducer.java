package com.example;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

public class JaccardCalculatorReducer extends Reducer<Text, IntWritable, Text, Text> {
    private static final Map<String, Integer> DOC_WORD_COUNTS = new HashMap<>();

    static {
        DOC_WORD_COUNTS.put("Document1", 7);
        DOC_WORD_COUNTS.put("Document2", 6);
        DOC_WORD_COUNTS.put("Document3", 5);
    }

    @Override
    public void reduce(Text key, Iterable<IntWritable> values, Context context)
            throws IOException, InterruptedException {

        int commonWords = 0;
        for (IntWritable val : values) {
            commonWords += val.get();
        }

        String[] docs = key.toString().split(",");
        String doc1 = docs[0];
        String doc2 = docs[1];

        int wordsDoc1 = DOC_WORD_COUNTS.get(doc1);
        int wordsDoc2 = DOC_WORD_COUNTS.get(doc2);
        int union = wordsDoc1 + wordsDoc2 - commonWords;
        double jaccard = (double) commonWords / union;
        String output = String.format("\"%s, %s Similarity: %.2f\"", doc1, doc2, jaccard);
        context.write(new Text(""), new Text(output));
    }
}
