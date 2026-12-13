package org.example.giftapi.Present;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PresentService {

    private final PresentRepository presentRepository;
}
