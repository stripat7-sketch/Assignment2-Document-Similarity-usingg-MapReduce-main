package com.example;

import java.io.IOException;
import java.util.StringTokenizer;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

public class DocumentSimilarityMapper extends Mapper<Object, Text, Text, Text> {

    private Text word = new Text();
    private Text documentId = new Text();

    @Override
    public void map(Object key, Text value, Context context)
            throws IOException, InterruptedException {

        String line = value.toString();
        int firstSpace = line.indexOf(' ');
        if (firstSpace == -1) return;

        String docId = line.substring(0, firstSpace).trim();
        String content = line.substring(firstSpace + 1).trim();
        StringTokenizer tokenizer = new StringTokenizer(content);

        while (tokenizer.hasMoreTokens()) {
            String token = tokenizer.nextToken().toLowerCase();
            word.set(token);
            documentId.set(docId);
            context.write(word, documentId);
        }
    }
}
