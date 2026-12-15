"""Upload the six reviewed conversations and request a quote only."""
import getpass
import sys
import time
import approved
from repair import d

IDS = approved.ORIGINAL


def quote(api,path,receipt):
    if not receipt.exists():
        uploaded = api.upload_file(path,name="YatraLM CP7D six-example pilot")
        receipt.write_text(uploaded.dataset_id,encoding="utf8")
    dataset_id = receipt.read_text(encoding="utf8").strip()
    for _ in range(24):
        state = api.get_status(dataset_id)
        if state.status=="awaiting_input":
            d.require(state.row_count==len(IDS),"Unexpected row count")
            return api.adapt(dataset_id,column_mapping={"chat":"messages"},
                             job_specification={"max_rows":len(IDS)},estimate=True).estimated_credits_consumed
        d.require(state.status in ("pending","running"),"Check the dataset dashboard")
        time.sleep(5)
    raise TimeoutError("Check upload status before retrying")


def main():
    data = approved.prepare()
    if not data:
        print("Waiting for review of all six pilot IDs. No upload.")
        return
    base = d.LAB/"private"/("cp7d-"+d.digest(d.encode(data).encode())[:16])
    approved.repair.save(base.with_suffix(".jsonl"),data)
    if sys.argv[1:]!=["--quote"]:
        print("Local checks passed. No upload.")
        return
    if (d.LAB/"private/cp7d-run.json").exists():
        print("Pilot already submitted via Adaption. Check its receipt instead of uploading again.")
        return
    from adaption import Adaption
    d.require(sys.stdin.isatty(),"Use an interactive terminal")
    key = getpass.getpass("Adaption API key for the selected account (hidden): ").strip()
    d.require(key,"No key supplied")
    with Adaption(api_key=key,max_retries=0) as client:
        print("Estimated credits:",quote(client.datasets,base.with_suffix(".jsonl"),base.with_suffix(".id")))


if __name__=="__main__":
    try:
        main()
    except Exception as exc:
        print("Stopped:",type(exc).__name__,getattr(exc,"status_code",""))
        sys.exit(1)
