package de.vzg.reposis.tools.gazin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class GazinMetadata {

    private String file;
    private String source;
    private String performer;
    private String author_composer;
    private String title;
    private String genre;
    private String year;
    private String kurdish_transcription;
    private String kurdish_proofreading;
    private String turkish_translation;
}
