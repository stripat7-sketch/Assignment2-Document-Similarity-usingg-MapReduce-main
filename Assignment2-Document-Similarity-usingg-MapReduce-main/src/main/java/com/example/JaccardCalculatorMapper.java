package com.example;

import java.io.IOException;
import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

public class JaccardCalculatorMapper extends Mapper<Object, Text, Text, IntWritable> {

    private Text documentPair = new Text();
    private IntWritable one = new IntWritable(1);

    @Override
    public void map(Object key, Text value, Context context)
            throws IOException, InterruptedException {

        String[] parts = value.toString().split("\\s+");
        if (parts.length == 2) {
            documentPair.set(parts[0]);
            context.write(documentPair, one);
        }
    }
}
