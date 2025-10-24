package org.example.batchdemo.C04.job;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.RequiredArgsConstructor;
import org.example.batchdemo.C04.mapper.TextOrderDataMapper;
import org.example.batchdemo.C04.model.OrderData;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.file.FlatFileParseException;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.item.json.JacksonJsonObjectMarshaller;
import org.springframework.batch.item.json.builder.JsonFileItemWriterBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@RequiredArgsConstructor
public class ConvertOrderDataJobConfigurationEx {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager txManager;

    @Bean
    public Job orderDataConvertJob() {
        return new JobBuilder("orderDataConvertJob", jobRepository)
                .start(aggregateOrderDataStep(jobRepository, txManager))
                .build();
    }

    @Bean
    public OrderExceptionListener orderExceptionListener() {
        return new OrderExceptionListener();
    }

    @StepScope
    public Step aggregateOrderDataStep(JobRepository jobRepository, PlatformTransactionManager txManager) {
        return new StepBuilder("aggregateOrderDataStep", jobRepository)
                .<OrderData, OrderData>chunk(15, txManager)
                .faultTolerant()
                .skip(FlatFileParseException.class)
                .skipLimit(Integer.MAX_VALUE)
                // reader
                .reader(
                        new FlatFileItemReaderBuilder<OrderData>()
                                .name("textOrderDataReader")
                                .resource(new ClassPathResource("/in/order_data_ng.txt"))
                                .lineMapper(new TextOrderDataMapper())
                                .build()
                )
                // processor
                // writer
                .writer(
                        new JsonFileItemWriterBuilder<OrderData>()
                                .name("orderJsonDataWriter")
                                .resource(new FileSystemResource("src/main/resources/out/order_data_ng.json"))
                                .jsonObjectMarshaller(
                                        new JacksonJsonObjectMarshaller<>(
                                                new ObjectMapper()
                                                        .registerModule(new JavaTimeModule())
                                        )
                                )
                                .build()
                )
                .listener(orderExceptionListener())
                .build();
    }
}
