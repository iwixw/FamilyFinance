






    def _load_stats(self):
        try:
            with open(self.stats_file, encoding="utf-8") as f:
                return json.load(f)
        except Exception:
            return {"played": 0, "won": 0, "streak": 0, "max_streak": 0}

    def _save_stats(self):
        try:
            with open(self.stats_file, "w", encoding="utf-8") as f:
                json.dump(self.stats, f, ensure_ascii=False)
        except Exception:
            pass
