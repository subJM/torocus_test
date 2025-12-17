package scanning.chain.factory;


import scanning.chain.ChainScanner;
import scanning.chain.impl.ETHChainScanner;
import scanning.chain.impl.SolChainScanner;
import scanning.chain.impl.TronChainScanner;
import scanning.commons.enums.ChainType;

/**
 * Factory class, get scanner
 */
public class ChainScannerFactory {

    /**
     * get scanner
     * @param chainType
     * @return
     */
    public static ChainScanner getChainScanner(ChainType chainType) {
        switch (chainType) {
            case ETH:
                return new ETHChainScanner();
            case SOL:
                return new SolChainScanner();
            case TRON:
                return new TronChainScanner();
        }

        return null;
    }
}
