package com.angelbroking.service;

import com.angelbroking.dto.InstrumentDTO;
import com.angelbroking.entity.Instrument;
import com.angelbroking.repository.InstrumentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service("instrumentService")
@Slf4j
public class InstrumentService {

    private Map<String, String> symbolTokenMap;

    @Autowired
    InstrumentRepository instrumentRepository;

    @Value("${app.market.init.data.loading:false}")
    private Boolean isDataLoadingEnabled;

    private InstrumentDTO[] instrumentDTOS = null;

    @PostConstruct
    public void process() throws IOException {
        if (!isDataLoadingEnabled) {
            return;
        }
        log.info("Loading symbols information...");
        ObjectMapper object = new ObjectMapper();
        InstrumentDTO[] instruments = findAllInstruments();
        if (instruments.length > 0) {
            symbolTokenMap = new HashMap<>(instruments.length);
            instrumentRepository.deleteAll();
            save(instruments);
        }
        log.info("Loaded symbols information");

    }

    public void save(InstrumentDTO[] instruments) {
        for (InstrumentDTO instrumentDTO : instruments) {
            if (instrumentDTO.getSymbol().endsWith("EQ") && "NSE".equalsIgnoreCase(instrumentDTO.getSeg())) {
                Instrument instrument = new Instrument();
                instrument.setName(instrumentDTO.getName());
                instrument.setSymbol(instrumentDTO.getSymbol().replace("-EQ", ""));
                instrument.setToken(instrumentDTO.getToken());
                instrument.setSeg(instrumentDTO.getSeg().contains("nse") || instrumentDTO.getSeg().contains("NSE") ? "NSE" : "BSE");
                symbolTokenMap.put(instrument.getSymbol(), instrument.getToken());
                symbolTokenMap.put(instrument.getToken(), instrument.getSymbol());
            }
        }

//        instrumentRepository.saveAll(filteredInstruments);
    }

    public String getTokenBySymbol(String token) {
        return symbolTokenMap.get(token);
    }

    public String getSymbolByToken(String symbol) {
        log.info("Symbol {} ", symbol);
        return symbolTokenMap.get(symbol);
    }

    public InstrumentDTO[] findAllInstruments() throws IOException {
        if (instrumentDTOS == null) {
            ObjectMapper object = new ObjectMapper();
            instrumentDTOS = object.readValue(
                    new URL("https://margincalculator.angelbroking.com/OpenAPI_File/files/OpenAPIScripMaster.json"), InstrumentDTO[].class);
        }
        return instrumentDTOS;
    }


    public Iterable<Instrument> findAll() {
        return instrumentRepository.findAll();
    }

    public Optional<Instrument> findInstrumentBySymbol(String symbol) {
        return instrumentRepository.findOneBySymbol(symbol);
    }


}
