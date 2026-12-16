"""Fictional quote comparisons. All prices and times come from the user turns."""
from datetime import datetime,timedelta
from repair import v2,d


def sample(city,lang,family,turns):
    r=v2.candidate(city,lang,"grounded-"+family,turns)
    r["origin"]="synthetic-grounded-v1"
    del r["id"]
    r["id"]=d.digest(d.encode(r).encode())[:20]
    return r


def cases():
    for i,city in enumerate(d.SPLITS["train"]):
        for j,lang in enumerate(d.LANG):
            n=2+(i+j)%4
            rate=350+30*i+10*j
            total=rate*n
            limit=total+[100,-150,0][(i+j)%3]
            balance=limit-total
            gap=abs(balance)
            question=[
                f"We're a group of {n} in {city}. Our guide quoted ₹{rate} each. Can we keep the total within ₹{limit}?",
                f"{city} में हम {n} लोग हैं। गाइड ने हर व्यक्ति के ₹{rate} माँगे हैं। क्या ₹{limit} में काम चल जाएगा?",
                f"{city} mein hum {n} log hain. Guide ka charge ₹{rate} per person hai. Budget ₹{limit} hai. Fit hoga?"][j]
            result=[
                [f"That's ₹{gap} over budget.","That uses your full budget.",f"You have ₹{gap} left."],
                [f"बजट से ₹{gap} ज़्यादा हैं।","पूरा बजट लग जाएगा।",f"₹{gap} बचेंगे।"],
                [f"Budget se ₹{gap} zyada hai.","Poora budget lag jayega.",f"₹{gap} bachenge."]][j][1+(balance>0)-(balance<0)]
            yield sample(city,lang,"guide-cap",[question,f"{n} × ₹{rate} = ₹{total}. {result}"])

            day=6+i
            nights=2+(i+j)%3
            start=day+nights
            q=[f"My {city} reservation is from {day} May to checkout on {start} May. How many nights should I be charged for?",
               f"{city} में {day} मई को चेक इन है और {start} मई की सुबह कमरा छोड़ना है। कितनी रातों का किराया बनेगा?",
               f"{city} hotel mein {day} May ko check-in aur {start} May ko subah checkout hai. Kitni nights book karun?"][j]
            a=[f"{nights} nights. The last night is {start-1} May, before you check out on {start} May.",
               f"{nights} रातों का किराया बनेगा। आखिरी रात {start-1} मई की होगी।",
               f"{nights} nights book karo. Last night {start-1} May ki hogi."][j]
            yield sample(city,lang,"nights",[q,a])

            end=datetime(2026,1,1,9+i,10*j+5)
            ride=25+5*i
            wait=10+5*j
            at=end.strftime("%H:%M")
            latest=(end-timedelta(minutes=ride+wait)).strftime("%H:%M")
            q=[f"In {city} my pickup is at {at}. I need {ride} minutes to get there and want to arrive {wait} minutes early. Give me just the latest departure time.",
               f"{city} में गाड़ी {at} बजे आएगी। वहाँ तक जाने में {ride} मिनट लगेंगे। मुझे {wait} मिनट पहले पहुँचना है। सिर्फ़ निकलने का समय बताओ।",
               f"{city} mein pickup {at} pe hai. {ride} min ka raasta hai aur {wait} min pehle pahunchna hai. Sirf nikalne ka time batao."][j]
            yield sample(city,lang,"pickup",[q,latest])

            paid=500+100*i
            fee=50*(1+j)
            refunded=paid-fee
            cash=1800+150*i
            q=[f"My {city} trip fund is ₹{cash}. I paid a ₹{paid} deposit from it. The host will refund everything except ₹{fee}. What can I spend before and after it clears?",
               f"{city} के लिए ₹{cash} थे। उसी में से ₹{paid} जमा किए। ₹{fee} काटकर बाकी वापस मिलेंगे। अभी और पैसे लौटने के बाद कितने होंगे?",
               f"{city} trip ke ₹{cash} mein se ₹{paid} deposit diya. ₹{fee} cut karke refund aayega. Abhi aur refund ke baad kitna use kar sakta hoon?"][j]
            a=[f"₹{cash-paid} now. Once the ₹{refunded} refund arrives, you'll have ₹{cash-fee} if you haven't spent anything else.",
               f"अभी ₹{cash-paid} बचे हैं। ₹{refunded} वापस आने पर ₹{cash-fee} होंगे, अगर बीच में और खर्च नहीं हुआ।",
               f"Abhi ₹{cash-paid} hain. ₹{refunded} refund aane par ₹{cash-fee} honge agar aur kuch spend nahi kiya."][j]
            yield sample(city,lang,"deposit-return",[q,a])

            chosen,other=v2.GUIDES[city][1][:2]
            if (i+j)%2: chosen,other=other,chosen
            turns=[
                [f"Put just one stop on my {city} plan. I saved {chosen} and {other}.","Which one would you like to keep?",f"Remove {other}. Reply with the remaining name only.",chosen],
                [f"{city} में {other} और {chosen} की सूची बनाई थी। एक जगह हटानी है।","कौन सी जगह हटाऊँ?",f"{other} हटा दो। सिर्फ़ बची हुई जगह का नाम लिखो।",chosen],
                [f"{city} ke liye {chosen} aur {other} shortlist kiye the. Ek hi rakhna hai.","Kaunsi jagah rakhni hai?",f"{other} nahi jaana. Bas doosri jagah ka naam batao.",chosen]][j]
            yield sample(city,lang,"choose-stop",turns)

            cap=2500+100*i
            unit=600+25*j
            people=2+i%3
            fare=people*unit
            after=cap-fare
            q=[f"I have ₹{cap} for {city}. A shared ride costs ₹{unit}. How much would I have left?",
               f"{city} के लिए ₹{cap} हैं। साझा गाड़ी का किराया ₹{unit} बताया है। कितना बचेगा?",
               f"{city} mein ₹{cap} budget hai. Shared cab ₹{unit} bol rahe hain. Baaki kitna bachega?"][j]
            ask=["Is that for the whole group or per person? If it's per person, how many seats do you need?",
                 "ये पूरी गाड़ी का किराया है या एक सीट का? अगर एक सीट का है तो कितनी सीटें चाहिए?",
                 "Ye total hai ya per seat? Per seat hai toh kitni seats chahiye?"][j]
            reply=[f"Per seat. There are {people} of us.",f"एक सीट का है। हम {people} लोग हैं।",f"Per seat. Hum {people} log hain."][j]
            result=[f"The ride costs ₹{fare} for {people} seats. You'll have ₹{after} left.",
                    f"{people} सीटों का किराया ₹{fare} होगा। ₹{after} बचेंगे।",
                    f"{people} seats ke ₹{fare} lagenge. ₹{after} bachenge."][j]
            yield sample(city,lang,"seat-unit",[q,ask,reply,result])
