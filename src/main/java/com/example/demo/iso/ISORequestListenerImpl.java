package com.example.demo.iso;

import org.jpos.iso.ISOException;
import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISORequestListener;
import org.jpos.iso.ISOSource;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import ch.qos.logback.classic.Logger;

@Component
public class ISORequestListenerImpl implements ISORequestListener {
	
    private final Logger log = (Logger) LoggerFactory.getLogger(ISORequestListenerImpl.class);

    @Override
    public boolean process(ISOSource source, ISOMsg m) {
        try {
            log.info("Received ISO message MTI={} : {}", m.getMTI(), IsoMessageUtils.dump(m));
            // contoh baca field
            String channel = m.hasField(41) ? m.getString(41) : null;
            log.info("Field 41 (Channel): {}", channel);

            // Buat response: copy incoming lalu ubah MTI menjadi response MTI (0200 -> 0210)
            ISOMsg resp = (ISOMsg) m.clone();
            String mti = m.getMTI();
            // simple rule: if request is 0200 -> 0210, 0800->0810 etc.
            if (mti != null && mti.length() == 4) {
                char function = mti.charAt(2);
                char responseFunction = (char) (function + 1);
                String respMti = mti.substring(0,2) + responseFunction + mti.substring(3);
                resp.setMTI(respMti);
            } else {
                resp.setMTI("9999"); // fallback
            }

            // set response code (contoh)
            resp.set(39, "00");
            source.send(resp);
            log.info("Sent response MTI={} : {}", resp.getMTI(), IsoMessageUtils.dump(resp));
        } catch (ISOException e) {
            log.error("Failed to process ISO message", e);
            return false;
        } catch (Exception e) {
            log.error("Unexpected error", e);
            return false;
        }
        return true; // indicates message was processed
    }

}
