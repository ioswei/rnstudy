import os

# Define your search words and corresponding imports here
search_import_mapping = {
    "FSPagerView":
    "import class SiSYPHEUIKit.FSPagerView",
    "FSPagerViewTransformer":
    "import class SiSYPHEUIKit.FSPagerViewTransformer",
    "FSPagerViewDelegate":
    "import protocol SiSYPHEUIKit.FSPagerViewDelegate",
    "FSPagerViewCell":
    "import class SiSYPHEUIKit.FSPagerViewCell",
    "FSPageControl":
    "import class SiSYPHEUIKit.FSPageControl",
    "FSPagerViewDataSource":
    "import protocol SiSYPHEUIKit.FSPagerViewDataSource",
    "FSPagerViewLayoutAttributes":
    "import class SiSYPHEUIKit.FSPagerViewLayoutAttributes",
    # Add more mappings as needed
}


def find_swift_files(directory):
    swift_files = []
    for root, dirs, files in os.walk(directory):
        for file in files:
            if file.endswith(".swift"):
                swift_files.append(os.path.join(root, file))
    return swift_files


def find_import_line(file_path):
    with open(file_path, "r") as file:
        lines = file.readlines()
        for i, line in enumerate(lines):
            if line.startswith("import "):
                return i
            if line.startswith("class "):
                return i - 1
            if line.startswith("enum "):
                return i - 1
            if line.startswith("struct "):
                return i - 1
    return None


def add_import_above_first_import(file_path, import_statement):
    import_line_index = find_import_line(file_path)
    if import_line_index is not None:
        with open(file_path, "r+") as file:
            content = file.readlines()
            if import_statement + "\n" not in content:  # Check if import statement already exists
                content.insert(import_line_index, import_statement + "\n")
                file.seek(0)
                file.writelines(content)
                print(
                    f"Added import statement '{import_statement}' in file: {file_path}"
                )
            else:
                print(
                    f"Import statement '{import_statement}' already exists in file: {file_path}"
                )


def recursively_add_import(directory):
    swift_files = find_swift_files(directory)
    for file_path in swift_files:
        with open(file_path, "r") as file:
            content = file.read()
            for search_word, import_statement in search_import_mapping.items():
                if search_word in content:
                    add_import_above_first_import(file_path, import_statement)
                    print(f"Processed file: {file_path}")


# Get directory of the current Python script
directory_path = os.path.dirname(__file__)

print("Processing:", directory_path)
recursively_add_import(directory_path)
