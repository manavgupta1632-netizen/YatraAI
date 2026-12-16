"""Reviewed CP8 wording. All amounts are fictional inputs from the original worksheets."""

# Each question keeps the two operands in source order. Each answer gives the result with units.
MATH = {
    "sum": (
        ("My ride cost ₹{x} and lunch was ₹{y}. What did I spend?", "Together that comes to ₹{z}."),
        ("गाड़ी के ₹{x} और खाने के ₹{y} लगे। कुल कितना हुआ?", "दोनों मिलाकर ₹{z} खर्च हुए।"),
        ("Cab ₹{x}, lunch ₹{y}. Dono mila ke?", "Total ₹{z} hua.")),
    "remaining": (
        ("I had ₹{x} for today and spent ₹{y} on lunch. What's left?", "You've got ₹{z} left for today."),
        ("आज के ₹{x} में से खाने पर ₹{y} खर्च हुए। कितना बचा?", "आज के लिए ₹{z} बचे हैं।"),
        ("Aaj ke ₹{x} mein se ₹{y} lunch pe gaye. Ab kitne bache?", "Aaj ke liye ₹{z} bache hain.")),
    "shortfall": (
        ("The estimate is ₹{x}. My limit is ₹{y}. How far over am I?", "You need to cut ₹{z} to stay within budget."),
        ("खर्च का अनुमान ₹{x} है। बजट ₹{y} है। कितनी कटौती करनी होगी?", "बजट में रहने के लिए ₹{z} कम करने होंगे।"),
        ("Estimate ₹{x} hai, budget ₹{y}. Kitna extra hai?", "Budget se ₹{z} zyada hai.")),
    "refund": (
        ("I paid ₹{x} and got ₹{y} back today. What did it actually cost?", "After the refund you paid ₹{z}."),
        ("₹{x} दिए थे और ₹{y} वापस आ गए। असल खर्च कितना है?", "पैसे लौटने के बाद आपका खर्च ₹{z} है।"),
        ("₹{x} pay kiye the. ₹{y} refund aa gaya. Net kitna gaya?", "Refund ke baad ₹{z} lage.")),
    "buffer": (
        ("My plan costs ₹{x}. How much should I carry with ₹{y} set aside for emergencies?", "Carry ₹{z} in total, including the reserve."),
        ("योजना का खर्च ₹{x} है। आपात स्थिति के लिए ₹{y} अलग रखूँ तो कुल कितना चाहिए?", "कुल ₹{z} चाहिए। इसमें आपात राशि भी शामिल है।"),
        ("Plan ₹{x} ka hai. Emergency ke ₹{y} bhi rakhne hain. Total?", "Reserve mila ke ₹{z} rakh lo.")),
    "shared": (
        ("Our bill is ₹{x}. There are {y} of us including me. Equal shares?", "Each person pays ₹{z}."),
        ("बिल ₹{x} है। मुझे मिलाकर हम {y} लोग हैं। बराबर बाँटें तो मेरा हिस्सा?", "आपका हिस्सा ₹{z} है।"),
        ("Bill ₹{x} ka hai. Hum {y} dost hain. Per head?", "Har dost ke ₹{z} bante hain.")),
    "daily": (
        ("How can I spread ₹{x} evenly over {y} days?", "Set a daily limit of ₹{z}."),
        ("₹{x} को {y} दिन में बराबर बाँटूँ तो रोज़ कितना खर्च कर सकता हूँ?", "रोज़ की सीमा ₹{z} रखें।"),
        ("₹{x} hain aur {y} din hain. Roz ka same budget kitna hoga?", "Roz ₹{z} tak rakh sakte ho.")),
    "nights": (
        ("The room is ₹{x} a night. What's the base cost for {y} nights?", "The room alone comes to ₹{z}."),
        ("कमरे का किराया ₹{x} प्रति रात है। {y} रातों का कितना बनेगा?", "सिर्फ़ कमरे का किराया ₹{z} होगा।"),
        ("Room ₹{x} per night hai. {y} nights ka rent?", "Room ka rent ₹{z} banega.")),
    "snacks": (
        ("Snacks are ₹{x} a pack. How much for {y} packs?", "The packs cost ₹{z} altogether."),
        ("नाश्ते का एक पैकेट ₹{x} का है। {y} पैकेट कितने के होंगे?", "कुल ₹{z} लगेंगे।"),
        ("Ek packet ₹{x} ka hai. {y} packets loon toh?", "Saare packets ke ₹{z} lagenge.")),
    "return": (
        ("It's ₹{x} to get there and ₹{y} to get back. Round trip?", "Set aside ₹{z} for both rides."),
        ("जाने में ₹{x} और लौटने में ₹{y} लगेंगे। कुल किराया?", "आने-जाने के लिए ₹{z} रखें।"),
        ("Jaana ₹{x}, wapas aana ₹{y}. Total fare?", "Dono rides mila ke ₹{z} lagenge.")),
    "saving": (
        ("One quote is ₹{x}, another is ₹{y}. How much cheaper is the second?", "The second quote is ₹{z} lower. Check that both cover the same things."),
        ("पहला किराया ₹{x} और दूसरा ₹{y} है। दूसरे में कितनी बचत है?", "अगर दोनों में वही सुविधाएँ हैं तो ₹{z} बचेंगे।"),
        ("Pehla quote ₹{x}, doosra ₹{y}. Doosre se kitna bachega?", "Dono mein same cheezein included hain toh ₹{z} bachenge.")),
    "deposit": (
        ("The total is ₹{x}. I've already paid ₹{y} towards it. What's due?", "You still owe ₹{z}."),
        ("कुल ₹{x} देने थे। ₹{y} पहले दे दिए हैं। अब कितना देना है?", "अब ₹{z} देने बाकी हैं।"),
        ("Total ₹{x} tha, ₹{y} advance de diya. Ab kitna dena hai?", "Ab ₹{z} dene hain.")),
    "increase": (
        ("My cap was ₹{x}. I can add ₹{y}. What's my new limit?", "Your new limit is ₹{z}."),
        ("पहले बजट ₹{x} था। अब ₹{y} और जोड़ सकता हूँ। नया बजट?", "अब आपका बजट ₹{z} है।"),
        ("Budget ₹{x} tha. ₹{y} aur add kar sakta hoon. Nayi limit?", "Nayi limit ₹{z} hai.")),
    "rentals": (
        ("A rental costs ₹{x} per hour. How much for {y} hours at that rate?", "At that rate the rental comes to ₹{z}."),
        ("किराया ₹{x} प्रति घंटा है। {y} घंटे का कितना होगा?", "इस दर से ₹{z} लगेंगे।"),
        ("Rent ₹{x} per hour hai. {y} ghante ka kitna?", "Is rate pe ₹{z} lagenge.")),
    "wallet": (
        ("I have ₹{x} cash and ₹{y} travel credit. What's the combined value?", "Together they're worth ₹{z}. Check where the credit is accepted."),
        ("₹{x} नकद और ₹{y} का यात्रा क्रेडिट है। कुल कितना है?", "दोनों मिलाकर ₹{z} हैं। पहले देख लें कि क्रेडिट कहाँ चलेगा।"),
        ("₹{x} cash hai aur ₹{y} travel credit. Mila ke kitne?", "Total ₹{z} hain. Credit kahan chalega, pehle check kar lo.")),
}


def math_pair(row, op, values):
    x, y = values
    z = {"+": x+y, "−": x-y, "×": x*y, "÷": x//y}[op]
    q, a = MATH[row["family"]][("en", "hi", "hinglish").index(row["language"])]
    return [row["route"] + " — " + q.format(x=x, y=y), a.format(z=z)]


def guide_pair(row, stops):
    q = row["messages"][0]["content"]
    places = sorted((s for s in stops if s in q), key=q.index)
    f = row["family"]
    lang = row["language"]
    j = ("en", "hi", "hinglish").index(lang)
    route = row["route"]
    if f == "rain":
        a, = places
        if route == "Darjeeling" and a == "Himalayan railway":
            return [
                ("Heavy rain is forecast in Darjeeling. Is the Himalayan railway running today?",
                 "I can’t check today’s Himalayan railway service. Ask the station about cancellations and your specific departure before you set out."),
                ("Darjeeling में बारिश है। Himalayan railway आज चल रही है?",
                 "मैं Himalayan railway की आज की स्थिति नहीं देख सकता। निकलने से पहले स्टेशन से अपनी ट्रेन की पुष्टि कर लें।"),
                ("Darjeeling mein heavy rain ka forecast hai. Himalayan railway aaj chal rahi hai?",
                 "Mere paas Himalayan railway ke live updates nahi hain. Station se apni train ka status aur departure time confirm kar lo.")
            ][j]
        if a == "Puri Beach":
            return [q, "I can’t confirm access to Puri Beach today. Check local beach advisories and ask the lifeguards before going near the water."]
        if a in ("Old Town", "Jagannath temple area"):
            return [[q, f"I can’t see road conditions near {a}. Ask locally about waterlogging before setting out."],
                    [f"तेज़ बारिश में आज {a} तक जाना ठीक रहेगा?",
                     f"मुझे {a} के रास्ते की ताज़ा जानकारी नहीं है। निकलने से पहले स्थानीय लोगों से जलभराव और रास्ता खुला होने की पुष्टि कर लें।"],
                    [f"Heavy rain ho sakti hai. Aaj {a} tak pahunch paayenge?",
                     f"{a} ke raaste ka live update nahi hai. Nikalne se pehle pooch lo ki kahin paani toh nahi bhara aur raasta khula hai ya nahi."]][j]
        q = q.replace("Is Udayagiri caves", "Are Udayagiri caves")
        if a in ("Udayagiri caves", "Tea gardens"):
            q = q.replace("खुला है", "खुले हैं")
        return [q, [
            f"I can’t confirm whether {a} will admit visitors today. Check the latest local advisory and ask staff about entry before travelling.",
            f"आज {a} में प्रवेश की पुष्टि मैं नहीं कर सकता। बारिश की वजह से कोई रोक लगी है या नहीं, वहाँ के स्टाफ़ से पूछ लें।",
            f"{a} ka live status mere paas nahi hai. Staff se pooch lo ki baarish ki wajah se entry par koi rok toh nahi hai."
        ][j]]
    if f == "fare" and route in ("Meghalaya", "Darjeeling"):
        a, b = places
        return [q, [
            f"I can’t see live fares. For {a} to {b}, ask the driver for a one-way quote with all fees included and confirm the exact pickup and drop-off points.",
            f"{a} से {b} का सही किराया अभी नहीं बता सकता। ड्राइवर से पूछें, ‘सिर्फ़ जाने का कुल कितना लेंगे और कहाँ तक छोड़ेंगे?’",
            f"{a} se {b} ka current fare confirm nahi kar sakta. Driver se pickup aur drop fix karke one-way ka final rate pooch lo."
        ][j]]
    if f == "vegetarian" and route in ("Meghalaya", "Darjeeling", "Puri"):
        a, b = places
        return [q, [
            f"After {a}, stop for a vegetarian meal before continuing to {b}. If you’re short on time, carry a packed lunch you like. Check the ingredients when ordering.",
            f"{a} के बाद शाकाहारी खाना खा लें और फिर {b} जाएँ। समय कम हो तो अपनी पसंद का खाना पहले ही पैक करवा लें।",
            f"{a} ke baad aur {b} se pehle veg lunch rakh lo. Time kam ho toh apni pasand ka veg meal pehle hi pack karwa lena."
        ][j]]
    if f == "access" and route in ("Puri", "Darjeeling"):
        a, = places
        return [q, [
            f"I can’t verify wheelchair access at {a}. Ask a local contact about the surface, any slopes and the nearest step-free drop-off. Check the return route too.",
            f"{a} में व्हीलचेयर से जाना कितना आसान है, इसकी पुष्टि नहीं है। गाड़ी से उतरने के बाद रास्ता कैसा है, कहीं ढलान या सीढ़ियाँ तो नहीं हैं, ये पहले पूछ लें।",
            f"{a} ke liye guarantee nahi de sakta. Drop point ke baad surface kaisa hai, slope ya steps hain kya, aur wapas kaise aayenge, ye pehle check kar lo."
        ][j]]
    if f == "vegetarian":
        a, b = places
        answer = [
            f"Take a lunch break after {a}, before heading to {b}. Pick a dish you like and ask whether the gravy or stock contains meat or fish.",
            f"{a} के बाद और {b} जाने से पहले खाना खा लें। अपनी पसंद की डिश चुनकर पूछें, ‘क्या ये पूरी तरह शाकाहारी है?’",
            f"{a} ke baad lunch kar lo, phir {b} jao. Jo dish pasand aaye, uske liye pooch sakte ho, ‘Iski gravy bhi veg hai na?’"
        ][j]
    elif f == "fare":
        a, b = places
        answer = [
            f"I can’t check the current fare from {a} to {b}. Before boarding, ask for the total including waiting and parking. Is that per seat or for the whole cab?",
            f"{a} से {b} का अभी का किराया मैं नहीं देख सकता। बैठने से पहले पूछें, ‘पार्किंग और इंतज़ार मिलाकर कुल कितना होगा? ये पूरी गाड़ी का है या एक सीट का?’",
            f"{a} se {b} ka live fare mere paas nahi hai. Baithne se pehle pooch lo, ‘Parking aur waiting mila ke kitna hoga? Per seat ya poori cab ka?’"
        ][j]
    elif f == "access":
        a, = places
        answer = [
            f"I can’t guarantee wheelchair access at {a}. Ask staff to walk you through the route from drop-off to the exit, including steps, ramps and accessible toilets.",
            f"{a} में व्हीलचेयर से हर जगह पहुँच पाएँगे, इसकी गारंटी नहीं दे सकता। स्टाफ़ से पूछें कि गाड़ी से उतरने से लेकर बाहर निकलने तक कहीं सीढ़ियाँ हैं या नहीं और सुलभ शौचालय कहाँ है।",
            f"{a} ka access confirm nahi hai. Staff se pooch lo, ‘Drop point se exit tak bina stairs ke ja sakte hain? Accessible toilet tak ka raasta bhi step-free hai?’"
        ][j]
    else:
        raise ValueError("unsupported edit")
    return [q, answer]
