package com.maoyan.movie.taskcenter.service.support.mafka;

import com.meituan.kafka.javaclient.common.utils.BrokerVerifiableProperties;
import com.meituan.mafka.client.producer.Partitioner.MafkaPartitionerImpl;

/**
 * Created by yutianyu on 2016/11/21.
 */
public class UserPartitioner extends MafkaPartitionerImpl {

    public UserPartitioner(BrokerVerifiableProperties props) {
        super(props);
    }

    @Override
    public int partition(Object key, int numPartitions) {
        long userId = (long) key;
        return (int) (userId % numPartitions);
    }
}