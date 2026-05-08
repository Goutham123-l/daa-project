from flask import Flask, request, jsonify, render_template
from flask_cors import CORS
import subprocess
import os

app = Flask(__name__)
CORS(app)

# ✅ SHOW FRONTEND
@app.route('/')
def home():
    return render_template("index.html")


@app.route('/shortest-path', methods=['POST'])
def shortest_path():
    data = request.json
    edges_input = data.get('edges', '')
    start = data.get('start')
    end = data.get('end')

    if not edges_input.strip():
        return jsonify({"error": "No edges provided"}), 400
    if not start:
        return jsonify({"error": "Start node is required"}), 400

    # ✅ VALIDATE NODES EXIST IN GRAPH
    valid_nodes = set()
    for line in edges_input.split('\n'):
        parts = line.strip().split()
        if len(parts) == 3:
            valid_nodes.add(parts[0])
            valid_nodes.add(parts[1])

    if start not in valid_nodes:
        return jsonify({"error": f"Start node '{start}' not found in graph."}), 400
        
    if end and end not in valid_nodes:
        return jsonify({"error": f"End node '{end}' not found in graph."}), 400

    # ✅ ENSURE JAVA IS COMPILED
    if not os.path.exists("ShortestPath.class"):
        try:
            subprocess.run(["javac", "ShortestPath.java"], check=True)
        except subprocess.CalledProcessError as e:
            return jsonify({"error": "Failed to compile Java algorithm."}), 500

    # ✅ RUN JAVA ALGORITHM via Subprocess
    end_val = end if end else "null"
    java_input = f"{start} {end_val}\n{edges_input}"

    try:
        process = subprocess.run(
            ["java", "ShortestPath"],
            input=java_input,
            text=True,
            capture_output=True,
            check=True
        )
    except subprocess.CalledProcessError as e:
        return jsonify({"error": "Java algorithm failed.", "details": e.stderr}), 500

    output_lines = process.stdout.strip().split('\n')
    
    # ✅ PREPARE RESPONSE
    result = {}
    for line in output_lines:
        line = line.strip()
        if not line:
            continue
        parts = line.split('|')
        if len(parts) == 3:
            node = parts[0]
            dist_str = parts[1]
            path_str = parts[2]
            
            result[node] = {
                "distance": "Unreachable" if dist_str == "Unreachable" else int(dist_str),
                "path": [] if dist_str == "Unreachable" else path_str.split(',')
            }

    if end and end not in result:
        result[end] = {
            "distance": "Unreachable",
            "path": []
        }

    return jsonify(result)


if __name__ == '__main__':
    app.run(host='0.0.0.0', port=10000)