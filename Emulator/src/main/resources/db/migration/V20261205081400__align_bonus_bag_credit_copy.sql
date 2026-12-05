-- Update only the untouched seed from V20260723120000. Keep operator-edited copy.
UPDATE hotelview_landing_slots
SET title = 'Bonus Bag II every 100 credits!',
    progress_label = 'Only 100/100 credits to go!'
WHERE id = 1
  AND type = 'bonus'
  AND BINARY title = 'Bonus Bag II every 120 credits!'
  AND BINARY progress_label = 'Only 120/120 credits to go!';
