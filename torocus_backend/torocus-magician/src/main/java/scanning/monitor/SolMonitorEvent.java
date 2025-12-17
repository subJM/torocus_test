package scanning.monitor;


import scanning.chain.model.TransactionModel;

/**
 * SOL listening events
 *
 * TODO In development.......
 */
public interface SolMonitorEvent {

    void call(TransactionModel transactionModel);
}
