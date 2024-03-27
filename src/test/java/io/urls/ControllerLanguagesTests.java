package io.urls;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource("classpath:test.properties")
@ContextConfiguration(initializers = {DbContextInitializer.class})
public class ControllerLanguagesTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void languagesList() throws Exception {
        this.mockMvc
                .perform(get("/languages"))
                .andDo(print())
                .andExpect(status().is4xxClientError());
                // .andExpect(content().string("[{\"code\":\"AA\"},{\"code\":\"AB\"},{\"code\":\"AE\"},{\"code\":\"AF\"},{\"code\":\"AK\"},{\"code\":\"AM\"},{\"code\":\"AN\"},{\"code\":\"AR\"},{\"code\":\"AS\"},{\"code\":\"AV\"},{\"code\":\"AY\"},{\"code\":\"AZ\"},{\"code\":\"BA\"},{\"code\":\"BE\"},{\"code\":\"BG\"},{\"code\":\"BH\"},{\"code\":\"BI\"},{\"code\":\"BM\"},{\"code\":\"BN\"},{\"code\":\"BO\"},{\"code\":\"BR\"},{\"code\":\"BS\"},{\"code\":\"CA\"},{\"code\":\"CE\"},{\"code\":\"CH\"},{\"code\":\"CO\"},{\"code\":\"CR\"},{\"code\":\"CS\"},{\"code\":\"CU\"},{\"code\":\"CV\"},{\"code\":\"CY\"},{\"code\":\"DA\"},{\"code\":\"DE\"},{\"code\":\"DV\"},{\"code\":\"DZ\"},{\"code\":\"EE\"},{\"code\":\"EL\"},{\"code\":\"EN\"},{\"code\":\"EO\"},{\"code\":\"ES\"},{\"code\":\"ET\"},{\"code\":\"EU\"},{\"code\":\"FA\"},{\"code\":\"FF\"},{\"code\":\"FI\"},{\"code\":\"FJ\"},{\"code\":\"FO\"},{\"code\":\"FR\"},{\"code\":\"FY\"},{\"code\":\"GA\"},{\"code\":\"GD\"},{\"code\":\"GL\"},{\"code\":\"GN\"},{\"code\":\"GU\"},{\"code\":\"GV\"},{\"code\":\"HA\"},{\"code\":\"HE\"},{\"code\":\"HI\"},{\"code\":\"HO\"},{\"code\":\"HR\"},{\"code\":\"HT\"},{\"code\":\"HU\"},{\"code\":\"HY\"},{\"code\":\"HZ\"},{\"code\":\"IA\"},{\"code\":\"ID\"},{\"code\":\"IE\"},{\"code\":\"IG\"},{\"code\":\"II\"},{\"code\":\"IK\"},{\"code\":\"IO\"},{\"code\":\"IS\"},{\"code\":\"IT\"},{\"code\":\"IU\"},{\"code\":\"JA\"},{\"code\":\"JV\"},{\"code\":\"KA\"},{\"code\":\"KG\"},{\"code\":\"KI\"},{\"code\":\"KJ\"},{\"code\":\"KK\"},{\"code\":\"KL\"},{\"code\":\"KM\"},{\"code\":\"KN\"},{\"code\":\"KO\"},{\"code\":\"KR\"},{\"code\":\"KS\"},{\"code\":\"KU\"},{\"code\":\"KV\"},{\"code\":\"KW\"},{\"code\":\"KY\"},{\"code\":\"LA\"},{\"code\":\"LB\"},{\"code\":\"LG\"},{\"code\":\"LI\"},{\"code\":\"LN\"},{\"code\":\"LO\"},{\"code\":\"LT\"},{\"code\":\"LU\"},{\"code\":\"LV\"},{\"code\":\"MG\"},{\"code\":\"MH\"},{\"code\":\"MI\"},{\"code\":\"MK\"},{\"code\":\"ML\"},{\"code\":\"MN\"},{\"code\":\"MR\"},{\"code\":\"MS\"},{\"code\":\"MT\"},{\"code\":\"MY\"},{\"code\":\"NA\"},{\"code\":\"NB\"},{\"code\":\"ND\"},{\"code\":\"NE\"},{\"code\":\"NG\"},{\"code\":\"NL\"},{\"code\":\"NN\"},{\"code\":\"NO\"},{\"code\":\"NR\"},{\"code\":\"NV\"},{\"code\":\"NY\"},{\"code\":\"OC\"},{\"code\":\"OJ\"},{\"code\":\"OM\"},{\"code\":\"OR\"},{\"code\":\"OS\"},{\"code\":\"PA\"},{\"code\":\"PI\"},{\"code\":\"PL\"},{\"code\":\"PS\"},{\"code\":\"PT\"},{\"code\":\"QU\"},{\"code\":\"RM\"},{\"code\":\"RN\"},{\"code\":\"RO\"},{\"code\":\"RU\"},{\"code\":\"RW\"},{\"code\":\"SA\"},{\"code\":\"SC\"},{\"code\":\"SD\"},{\"code\":\"SE\"},{\"code\":\"SG\"},{\"code\":\"SI\"},{\"code\":\"SK\"},{\"code\":\"SL\"},{\"code\":\"SM\"},{\"code\":\"SN\"},{\"code\":\"SO\"},{\"code\":\"SQ\"},{\"code\":\"SR\"},{\"code\":\"SS\"},{\"code\":\"ST\"},{\"code\":\"SU\"},{\"code\":\"SV\"},{\"code\":\"SW\"},{\"code\":\"TA\"},{\"code\":\"TE\"},{\"code\":\"TG\"},{\"code\":\"TH\"},{\"code\":\"TI\"},{\"code\":\"TK\"},{\"code\":\"TL\"},{\"code\":\"TN\"},{\"code\":\"TO\"},{\"code\":\"TR\"},{\"code\":\"TS\"},{\"code\":\"TT\"},{\"code\":\"TW\"},{\"code\":\"TY\"},{\"code\":\"UG\"},{\"code\":\"UK\"},{\"code\":\"UR\"},{\"code\":\"UZ\"},{\"code\":\"VE\"},{\"code\":\"VI\"},{\"code\":\"VO\"},{\"code\":\"WA\"},{\"code\":\"WO\"},{\"code\":\"XH\"},{\"code\":\"YI\"},{\"code\":\"YO\"},{\"code\":\"ZA\"},{\"code\":\"ZH\"},{\"code\":\"ZU\"}]"));
    }

}
