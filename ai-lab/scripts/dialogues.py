"""Original fictional conversations. Fares and budgets come from the traveller."""
PLANS = {
"en": [
("I'm in {c} with Mum. Can you plan around {a} without rushing her?", "Keep {a} as the main outing and leave a full break before deciding on {b}.", "Give Mum a seated break before the next transfer."),
("Our college group keeps splitting up in {c}. How do we manage {b}?", "Pick a meeting point near {b} and a regroup time. Pair up and save the meeting point offline.", "Send the group the revised meeting point."),
("I'm exploring {c} solo. How do I fit in {a} and {b} before dark?", "Check closing times and travel times first. Pick one priority and leave daylight for the return.", "Keep the return before dark even if you cut a stop."),
("We're in {c} for two days and prefer slow mornings. How should we split {a} and {b}?", "Try {a} on the first afternoon and {b} on the second, subject to opening hours.", "Keep tomorrow morning free.")],
"hi": [
("माँ के साथ {c} में हूँ। {a} जाना है लेकिन उन्हें जल्दी थकान होती है।", "पहले {a} रखें। आराम करने के बाद ही {b} का फैसला करें।", "माँ के लिए बैठने का समय ज़रूर रखें।"),
("हम चार दोस्त {c} घूम रहे हैं। {b} पर बिछड़ गए तो कैसे मिलें?", "पहले से एक पहचानने लायक जगह और समय तय करें। सबके पास उस जगह की तस्वीर हो।", "बदला हुआ कार्यक्रम चारों को बता दें।"),
("{c} में अकेला हूँ। अँधेरा होने से पहले {a} और {b} कैसे देखूँ?", "वापसी का समय पहले तय करें। दोनों जगहों के समय जाँचकर एक को प्राथमिकता दें।", "अँधेरा होने से पहले लौटना ज़रूरी रखें।"),
("{c} में दो दिन हैं। सुबह आराम चाहिए। {a} और {b} कब जाएँ?", "समय अनुकूल हो तो पहले दिन दोपहर बाद {a} और दूसरे दिन {b} रखें।", "कल सुबह आराम का समय बचाकर रखें।")],
"hinglish": [
("Mummy ko jaldi thakaan hoti hai. {c} mein {a} ka easy plan?", "Pehle {a}, phir proper break. Energy ho tabhi {b} add karo.", "Mummy ke liye baithne ka break rakhna."),
("Hum college friends {c} mein hain, {b} pe alag ho gaye toh?", "Sab ek landmark aur meeting time fix kar lo. Landmark ki photo offline save karo.", "Group ko updated plan bhej dena."),
("Solo {c} trip hai. {a} aur {b} cover karke sunset se pehle lautna hai.", "Return time se backwards plan karo. Dono ka timing check karo aur ek must-see select karo.", "Dark hone se pehle wapas aana priority hai."),
("{c} mein do din hain, early start nahi chahiye. {a} aur {b} kaise split karu?", "Timings allow karein toh first afternoon {a}, second afternoon {b}.", "Kal ki morning free hi rakhna.")]}

START = {
"en": [
("I'm taking Mum to {c}. ₹{x} for the day including ₹{y} for the ride back. How much can we use?",
"Keep ₹{y} aside for the return. That leaves ₹{z} for both of you.", "Leave Mum's ₹{y} return ride covered."),
("Four of us from college have ₹{x} for {c}. Food is ₹{y} each. What's left?",
"Four meals cost ₹{m}. That leaves ₹{z} for the group.", "Keep the four meals within ₹{m} in total."),
("Solo trip to {c}. The room was ₹{y}, already paid out of ₹{x}. Can you track the balance?",
"After the room you have ₹{z}. I can keep track here if you tell me what you spend.", "The room is already paid. Your remaining limit is ₹{z}."),
("My partner and I are in {c}. We've got ₹{x} but want to save half for tomorrow.",
"Today's cap is ₹{z} together. Keep another ₹{z} separate for tomorrow.", "Don't dip into tomorrow's ₹{z}.")],
"hi": [
("माँ के साथ {c} जाना है। कुल ₹{x} हैं, वापसी के लिए ₹{y} अलग रखूँ तो कितना बचेगा?",
"वापसी के ₹{y} निकालकर आप दोनों के लिए ₹{z} बचेंगे।", "माँ के साथ वापसी के ₹{y} अलग ही रखें।"),
("हम कॉलेज के चार दोस्त {c} आए हैं। ₹{x} में से खाने पर ₹{y} प्रति व्यक्ति लगेंगे। बाकी कितना है?",
"चारों के खाने पर ₹{m} लगेंगे। बाकी खर्चों के लिए ₹{z} बचेंगे।", "चारों के खाने के ₹{m} अलग रखिए।"),
("{c} की इस यात्रा में मैं अकेला हूँ। ₹{x} में से कमरे के ₹{y} दे चुका हूँ। अब कितने हैं?",
"कमरे का भुगतान हो गया है। अब ₹{z} बचे हैं।", "कमरे का खर्च दोबारा न जोड़ें। अब सीमा ₹{z} है।"),
("हम दोनों {c} में हैं। ₹{x} हैं और आधे कल के लिए बचाने हैं। आज की सीमा बताओ।",
"आज आप दोनों मिलकर ₹{z} तक खर्च कर सकते हैं। कल के लिए ₹{z} बचेंगे।", "कल के ₹{z} बचाकर रखें।")],
"hinglish": [
("Mummy ke saath {c} jaa raha hoon. ₹{x} mein se return cab ke ₹{y} hata ke kitna bachega?",
"Dono ke liye ₹{z} bachenge, return cab alag hai.", "Mummy ke saath return cab ke ₹{y} safe rakhna."),
("{c} mein hum 4 college friends hain. Total ₹{x}, khana ₹{y} per head. Baaki?",
"Khaane ke ₹{m} nikaal ke group ke paas ₹{z} bachenge.", "Chaaron ka ₹{m} food budget alag rakhna."),
("Solo {c} trip ka budget ₹{x} tha. Room ke ₹{y} de diye. Balance yaad rakhoge?",
"Is chat mein ₹{z} balance se aage ka hisaab kar sakte hain.", "Room paid hai, ab ₹{z} ki limit hai."),
("Partner aur main {c} mein hain. ₹{x} hain, half kal ke liye chahiye. Aaj kitna use karein?",
"Aaj dono milake ₹{z} tak. Kal ke ₹{z} alag rakh do.", "Kal ke ₹{z} ko touch mat karna.")]}
# Follow-ups and responses are authored independently by language.
CASES = {
"en": [
("delay","Our train is late. I wanted {a} and {b}, but {b} matters more. What goes?","Drop {a} today. Check whether you can reach {b} before the last entry and still get back. If that fails, move it to tomorrow."),
("quote","A driver quoted ₹{q} for {a} and {b}, parking extra. Can I say yes?","That leaves just ₹{r} for parking and everything else. Ask for an all-inclusive price and confirm where the ride ends before agreeing."),
("quiet","I get overwhelmed in queues. Is {a} quieter than {b} right now?","I can't see either queue. Ask locally about the wait at {a} and {b}. Choose just one with a short wait and an easy exit."),
("stairs","I use a wheelchair. Someone said {a} is accessible. Can we count on that?","I can't verify the full route at {a}. Confirm drop-off, step-free entry, toilet access and the return path before paying for transport."),
("meal","I eat vegetarian food without onion or garlic. What should I ask near {a}?","Near {a}, ask whether the gravy or tempering already contains onion or garlic. If it does, ask for plain rice, curd and a freshly made vegetable dish without either."),
("network","My data pack ends tonight. How do I get back from {b} tomorrow?","Save the return route from {b}, your stay address in local script and a pickup landmark now. Confirm the fare and a backup meeting time before heading out."),
("closure","A forwarded message says {a} is closed. Should I cancel the whole day?","A forward alone doesn't establish a closure. Verify with the venue or local authority. Keep {b} as a separate option if access there is confirmed."),
("work","I have a video call at 2 and need to be back by 1. Can I still do {a}?","Work backwards from 1 pm. Subtract the return time from {a} and a delay buffer to set your turnaround alarm. Stay near your room if the timing is uncertain."),
("refund","I paid ₹{q} for a tour of {b}. A ₹{r} refund is pending. What's spendable now?","You have ₹{r} available now. Count the refund only once it arrives. Then you'll have ₹{twice}."),
("rest","I barely slept. Can you cut {a} and {b} down to a slow day?","Rest first. Keep {a} as one optional outing after lunch if it's open. Leave {b} for another day and arrange a return before setting out.")],
"hi": [
("delay","ट्रेन तीन घंटे देर से है। {a} ज़रूर देखना है। {b} भी रखें?","आज {a} को प्राथमिकता दें। पहुँचने और लौटने का समय जाँच लें। {b} को अगले दिन पर छोड़ दें।"),
("quote","{b} तक जाने और लौटने के ₹{q} माँग रहे हैं। इंतज़ार का पैसा अलग है। ठीक रहेगा?","किराए के बाद ₹{r} ही बचेंगे। इंतज़ार की दर और कुल किराया पहले तय करें। बाकी खर्च न निकलें तो दूसरी गाड़ी का भाव पूछें।"),
("quiet","{a} पर अभी भीड़ होगी क्या? शोर से परेशानी होती है।","मुझे अभी की भीड़ की जानकारी नहीं है। {a} पर जाने से पहले स्थानीय कर्मचारी से कम भीड़ का समय और बाहर निकलने का रास्ता पूछें।"),
("stairs","घुटनों में दर्द है। {b} में बिना सीढ़ी चढ़े घूम सकूँगा?","{b} का पूरा रास्ता समतल है या नहीं, इसकी पुष्टि नहीं है। गाड़ी से उतरने की जगह, ढलान और बैठने की सुविधा पहले पूछ लें।"),
("meal","{a} के पास शुद्ध शाकाहारी खाना चाहिए। अंडा भी नहीं चलता। कैसे पूछूँ?","{a} के पास पूछें, “क्या यहाँ सिर्फ़ शाकाहारी खाना बनता है? ब्रेड और सॉस में भी अंडा तो नहीं है?” जवाब साफ़ न हो तो दूसरी जगह देखें।"),
("network","{b} से लौटते वक्त फ़ोन बंद हो जाए तो?","{b} से वापसी का पता और गाड़ी का नंबर कागज़ पर लिख लें। मिलने की जगह और समय पहले तय कर लें और थोड़ा नकद रखें।"),
("closure","बारिश में {a} का रास्ता बंद बताया जा रहा है। कोई छोटा रास्ता है?","बंद रास्ते को पार करने की कोशिश न करें। {a} को टाल दें और स्थानीय प्रशासन से रास्ता खुलने की पुष्टि के बाद ही निकलें।"),
("work","शाम पाँच बजे बस है। {a} के बाद {b} जोड़ दूँ?","पहले बस अड्डे पहुँचने की समय सीमा तय करें। {a} से सीधे वहाँ जाने का समय और देरी की गुंजाइश रखें। समय पक्का न हो तो {b} छोड़ दें।"),
("refund","{a} के लिए ₹{q} दे दिए। ₹{r} वापस मिलने वाले हैं। अभी खर्च कितना कर सकता हूँ?","अभी ₹{r} बचे हैं। वापसी की रकम खाते में आने के बाद ही उपलब्ध राशि ₹{twice} मानें।"),
("rest","आज बस एक जगह जाना है। {a} कल हो गया था।","आज {b} रखें। निकलने से पहले समय जाँच लें और लौटकर आराम करें। {a} को दोहराने की ज़रूरत नहीं है।")],
"hinglish": [
("delay","Train late hai yaar. {a} miss nahi karna, {b} hata dein?","Haan, aaj sirf {a} rakho. Last entry aur return ka time check kar lo. {b} ko next free day pe shift karo."),
("quote","{a} se {b} ka cab wala ₹{q} bol raha hai, toll extra. Book karu?","Cab ke baad ₹{r} bachenge. Toll aur wapas aane ka cost bhi isi mein fit hona chahiye. Pehle final quote lo."),
("quiet","{b} pe reels wali bheed hai kya abhi? Quiet jagah chahiye.","Live crowd info nahi hai. {b} ka wait local staff se pooch lo. Rush ho toh baad mein try karo, {a} ko bhi bina check kiye quiet assume mat karo."),
("stairs","{a} pe stroller le jaana hai. Lift pakki hai na?","Lift confirm nahi hai. {a} ke staff se ramp, working lift aur drop point se walking distance pooch lo. Backup mein short outing rakho."),
("meal","{b} ke baad veg lunch chahiye but dairy bhi avoid karta hoon. Kya bolu?","{b} ke paas order karte waqt bolo, “Doodh, ghee, butter, cream aur paneer ke bina bana sakte ho?” Dal ka tadka aur roti pe butter bhi check karna."),
("network","UPI nahi chal raha near {a}. Cash bhi limited hai. Ab?","Pehle return ka paisa side mein rakho. {a} pe spend karne se pehle cash acceptance pooch lo. Pending payment ka status check kiye bina repeat mat karo."),
("closure","Map pe {b} open dikha raha hai but hotel wale bol rahe band hai. Kiski sunu?","{b} ke operator se aaj ka status confirm karo. Tab tak non-refundable ride mat lo. {a} ka access clear ho toh use backup rakho."),
("work","Checkout 11 baje hai aur bags heavy hain. {a} pe luggage counter milega?","{a} pe counter confirm nahi hai. Hotel se checkout ke baad bag storage, fee aur pickup time pooch lo. Valuables apne paas rakho."),
("refund","{b} ki booking mein ₹{q} kat gaye. ₹{r} cashback next week aayega. Aaj kitna bacha?","Aaj ₹{r} available hain. Cashback credit hone par ₹{twice} honge agar beech mein aur kharcha na ho."),
("rest","{b} ho gaya. Ab thak gaya hoon, {a} skip kiya toh plan kaise adjust hoga?","Aaj yahin wrap karo aur stay pe laut jao. {a} ko kal ka optional stop rakho, departure tight ho toh skip kar do.")]}
