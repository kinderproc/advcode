package com.example;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class LogBatcherTest {

    @Test
    void test1() {
        DatabaseClient dbClientMock = Mockito.mock(DatabaseClient.class);
        LogBatcher batcher = new LogBatcher(10, 1000, dbClientMock);
        doNothing().when(dbClientMock).flush(any());
        batcher.addLog("Log1");
        batcher.addLog("Log2");
        batcher.addLog("Log3");

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {

        }

        verify(dbClientMock, times(1)).flush(any());
        batcher.shutdown();
    }

    @Test
    void test2() {
        DatabaseClient dbClientMock = Mockito.mock(DatabaseClient.class);
        int batchSize = 10;
        LogBatcher batcher = new LogBatcher(batchSize, 60000, dbClientMock);
        doNothing().when(dbClientMock).flush(any());

        for (int i = 0; i < batchSize + 1; i++) {
            batcher.addLog("Log-" + i);
        }

        verify(dbClientMock, times(1)).flush(any());
        batcher.shutdown();
    }

}