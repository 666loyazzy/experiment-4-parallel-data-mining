from pathlib import Path
import random

generator = random.Random(20261208)
transactions = []
for _ in range(20000):
    basket = set()
    if generator.random() < 0.60:
        basket.add('bread')
    if generator.random() < (0.65 if 'bread' in basket else 0.35):
        basket.add('milk')
    if generator.random() < (0.50 if 'bread' in basket and 'milk' in basket else 0.25):
        basket.add('eggs')
    for item, probability in [('fruit', 0.35), ('rice', 0.30), ('coffee', 0.25),
                              ('yogurt', 0.25 if 'milk' in basket else 0.10), ('tea', 0.15)]:
        if generator.random() < probability:
            basket.add(item)
    if not basket:
        basket.add('bread')
    transactions.append(','.join(sorted(basket)))
Path(__file__).with_name('transactions.txt').write_text('\n'.join(transactions) + '\n', encoding='utf-8', newline='\n')
