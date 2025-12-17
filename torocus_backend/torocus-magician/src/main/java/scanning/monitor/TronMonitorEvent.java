package scanning.monitor;


import scanning.chain.model.TransactionModel;

/**
 * Tron listening events
 *
 * TODO In development.......
 */
public interface TronMonitorEvent {

    void call(TransactionModel transactionModel);
}
