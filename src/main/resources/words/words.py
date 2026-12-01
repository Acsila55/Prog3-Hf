words_dict = {}

with open("words.txt", "r") as f:
    line = f.readline().strip()
    while line != "":
        if len(line) not in words_dict:
            words_dict[len(line)] = set(line)
        else:
            words_dict[len(line)].add(line)
        line = f.readline().strip()

language = "hungarian"

for i in range (4, 11):
    with open(f"{language}{str(i).zfill(2)}.txt", "w") as f:
        for line in words_dict[i]:
            f.write(f"{line}\n")