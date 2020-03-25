package com.maoyan.movie.taskcenter.service.support.mafka;

import com.meituan.kafka.javaclient.common.utils.BrokerVerifiableProperties;
import com.meituan.mafka.client.producer.Partitioner.MafkaPartitionerImpl;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * @Author wuwenliang
 * @Date 2019/7/19 上午10:49
 * @Email wuwenliang02@maoyan.com
 */
public class CustomizePartitioner extends MafkaPartitionerImpl {

    private static final Log logger = LogFactory.getLog(CustomizePartitioner.class);

    public CustomizePartitioner(BrokerVerifiableProperties props) {
        super(props);
    }

    @Override
    public int partition(Object key, int numPartitions) {
        if (key instanceof Integer) {
            return ((Integer) key) % numPartitions;
        }
        if (key instanceof Long) {
            return (int) ((Long) key % numPartitions);
        }
        return 0;
    }
}
