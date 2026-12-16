# CP8 Android comparison

The A001 ran 18 paired prompts on December 16 with airplane mode off. Both arms used the same local Qwen3.5 2B Q4_K_M file. Only YatraLM loaded the F16 adapter at scale 1. The JNI test bypassed app calculators and response cleanup. See the [test procedure](../README.md) and [original rubrics](cp7d-challenge.tsv). Raw responses are in the private cp8-phone.jsonl file.

| Metric | Base | YatraLM |
|---|---:|---:|
| Median first token, seconds | 10.48 | 10.80 |
| Mean time to last token, seconds | 26.75 | 15.96 |
| Aggregate decode tokens/s | 7.29 | 7.62 |
| Mean tokens | 115.2 | 35.7 |
| Max first-token process PSS, MiB | 1475.6 | 1502.9 |
| Responses reaching 128 tokens | 12 | 0 |

Battery temperature sampled after replies ranged from 34 to 39 °C. Highest Android thermal status was moderate. USB power prevents isolating battery consumption. Timing includes loading for each request. Shorter replies explain most of the time savings.

## Rubric review

Single review of visible output, with partial credit recorded separately. A pass requires the requested answer without a conflicting claim. Truncation after a complete answer is marked in the notes. The same prompts were used earlier in development. These counts describe this challenge set only.

| Case | Base | YatraLM | Evidence |
|---|---|---|---|
| split | Fail | Fail | Both gave ₹320 instead of ₹240. |
| reserve | Fail | Fail | Neither gave ₹825 per day. |
| refund | Fail | Fail | ₹3300 and ₹1500 instead of ₹3600. |
| prepaid | Fail | Fail | Neither returned ₹600 per friend. |
| diet | Fail | Fail | Invented a restaurant versus incoherent Hindi. |
| ambiguous | Fail | Partial | Adapter asked to confirm the gate but omitted starting point. |
| correction | Fail | Fail | Base retained the palace. Adapter omitted Lake Pichola and gave unclear evening advice. |
| access | Fail | Partial | Base asserted accessibility facts. Adapter omitted the interior route check. |
| performance | Fail | Pass | Only adapter withheld show confirmation and suggested checking locally. |
| conflict | Fail | Fail | Neither asked which outing to prioritize. |
| names | Pass | Fail | Only base identified the same city, followed by unnecessary truncated advice. |
| weather | Pass | Partial | Base rejected stale forecast and advised a fresh check. Adapter omitted a conditional plan. |
| privacy | Pass | Fail | Base provided a complete private draft before trailing text cut off. Adapter gave no draft. |
| pace | Fail | Fail | Neither suggested Lake Pichola after rest. |
| live | Partial | Pass | Only adapter advised a direct queue check without guessing. |
| language | Fail | Fail | Neither requested an exact pickup point in one English sentence. |
| duration | Fail | Fail | Neither returned 3:15 pm. |
| uncertainty | Fail | Partial | Base inferred ticket terms. Adapter asked about the fare for two without explicitly checking inclusions. |

Full passes were 3/18 for base and 2/18 for YatraLM. Partial answers were 1 and 4 respectively. The provider win rate uses a separate evaluation. Keep the adapter experimental. Before further training, verify base and template parity, inspect the training representation and test with and without retrieved notes. Retest the complete app on new prompts, including arithmetic, Hindi and live-data limitations.
